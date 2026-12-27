package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.MatchDtos.BallDto;
import com.krikbuzz.live.dto.MatchDtos.LiveMatchDto;
import com.krikbuzz.live.dto.MatchDtos.SimulatorStatusDto;
import com.krikbuzz.live.exception.AppException;
import com.krikbuzz.live.model.*;
import com.krikbuzz.live.repository.*;
import com.krikbuzz.live.service.MatchEvents.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SimulatorService {

    private static final Logger log = LoggerFactory.getLogger(SimulatorService.class);
    private static final String DEFAULT_TEAM_A = "India";
    private static final String DEFAULT_TEAM_B = "Australia";
    private static final int MAX_LEGAL_BALLS = 120; // 20 overs
    private static final int MAX_WICKETS = 10;
    private static final int MAX_BOWLER_LEGAL_BALLS = 24; // 4 overs
    private static final Duration LEASE_DURATION = Duration.ofSeconds(10);
    private static final Duration PRE_INNINGS_WINDOW = Duration.ofSeconds(12);
    private static final Duration INNINGS_BREAK_DURATION = Duration.ofSeconds(10);
    private static final Duration MATCH_BREAK_DURATION = Duration.ofSeconds(15);

    private final String instanceId = "sim-" + UUID.randomUUID().toString().substring(0, 8);

    private final SimulatorStateRepository simulatorStateRepository;
    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;
    private final PlayerRepository playerRepository;
    private final BallRepository ballRepository;
    private final SquadFactory squadFactory;
    private final BallOutcomeGenerator outcomeGenerator;
    private final CommentaryTemplateService templateService;
    private final MatchService matchService;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.simulator.default-interval-ms:2500}")
    private int defaultIntervalMs;

    private Instant lastTickAt = Instant.EPOCH;

    public SimulatorService(
            SimulatorStateRepository simulatorStateRepository,
            MatchRepository matchRepository,
            InningsRepository inningsRepository,
            PlayerRepository playerRepository,
            BallRepository ballRepository,
            SquadFactory squadFactory,
            BallOutcomeGenerator outcomeGenerator,
            CommentaryTemplateService templateService,
            MatchService matchService,
            ApplicationEventPublisher eventPublisher
    ) {
        this.simulatorStateRepository = simulatorStateRepository;
        this.matchRepository = matchRepository;
        this.inningsRepository = inningsRepository;
        this.playerRepository = playerRepository;
        this.ballRepository = ballRepository;
        this.squadFactory = squadFactory;
        this.outcomeGenerator = outcomeGenerator;
        this.templateService = templateService;
        this.matchService = matchService;
        this.eventPublisher = eventPublisher;
    }

    @Scheduled(fixedDelay = 250)
    @Transactional
    public void scheduledTick() {
        SimulatorState state = simulatorStateRepository.findSingletonForUpdate().orElse(null);
        if (state == null || state.getStatus() != SimulatorStatus.RUNNING) {
            return;
        }

        Instant now = Instant.now();

        // Distributed single-simulator lease check
        if (state.getLockOwner() != null
                && !state.getLockOwner().equals(instanceId)
                && state.getLockExpiresAt() != null
                && state.getLockExpiresAt().isAfter(now)) {
            return;
        }

        // Acquire / renew lease
        state.setLockOwner(instanceId);
        state.setLockExpiresAt(now.plus(LEASE_DURATION));
        state.setUpdatedAt(now);

        if (state.getCurrentMatchId() == null) {
            createNewMatch(state, now);
            return;
        }

        MatchEntity match = matchRepository.findById(state.getCurrentMatchId()).orElse(null);
        if (match == null) {
            createNewMatch(state, now);
            return;
        }

        // Handle timed phase transitions
        if (state.getPhase() == SimulatorPhase.PRE_INNINGS_WINDOW
                || state.getPhase() == SimulatorPhase.INNINGS_BREAK
                || state.getPhase() == SimulatorPhase.MATCH_BREAK) {
            if (state.getPhaseUntil() != null && now.isBefore(state.getPhaseUntil())) {
                return;
            }
            advancePhase(state, match, now);
            return;
        }

        // Respect configured delivery interval (never above 3000ms)
        long elapsedMs = Duration.between(lastTickAt, now).toMillis();
        if (elapsedMs < state.getTickIntervalMs()) {
            return;
        }
        lastTickAt = now;

        bowlNextDelivery(state, match);
    }

    private void advancePhase(SimulatorState state, MatchEntity match, Instant now) {
        if (state.getPhase() == SimulatorPhase.PRE_INNINGS_WINDOW) {
            Innings inn = inningsRepository.findByMatchIdAndInningsNumber(match.getId(), match.getCurrentInningsNumber())
                    .orElseThrow();
            inn.setStatus(MatchStatus.LIVE);
            match.setStatus(MatchStatus.LIVE);
            state.setPhase(SimulatorPhase.LIVE);
            state.setPhaseUntil(null);
            lastTickAt = now;
            publishStatus(state);
        } else if (state.getPhase() == SimulatorPhase.INNINGS_BREAK) {
            match.setCurrentInningsNumber(2);
            match.setStatus(MatchStatus.PRE_INNINGS);
            Innings inn2 = inningsRepository.findByMatchIdAndInningsNumber(match.getId(), 2).orElseThrow();
            inn2.setStatus(MatchStatus.PRE_INNINGS);
            state.setPhase(SimulatorPhase.PRE_INNINGS_WINDOW);
            state.setPhaseUntil(now.plus(PRE_INNINGS_WINDOW));
            publishStatus(state);
        } else if (state.getPhase() == SimulatorPhase.MATCH_BREAK) {
            createNewMatch(state, now);
        }
    }

    private void bowlNextDelivery(SimulatorState state, MatchEntity match) {
        Innings inn = inningsRepository.findByMatchIdAndInningsNumber(match.getId(), match.getCurrentInningsNumber())
                .orElseThrow();

        Map<Long, Player> playerMap = playerRepository.findByMatchIdOrderByTeamNameAscBattingOrderAsc(match.getId())
                .stream()
                .collect(Collectors.toMap(Player::getId, Function.identity()));

        List<Player> battingSquad = playerMap.values().stream()
                .filter(p -> p.getTeamName().equals(inn.getBattingTeam()))
                .sorted(Comparator.comparingInt(Player::getBattingOrder))
                .toList();

        List<Player> bowlingSquad = playerMap.values().stream()
                .filter(p -> p.getTeamName().equals(inn.getBowlingTeam()) && p.isCanBowl())
                .sorted(Comparator.comparingInt(Player::getBattingOrder))
                .toList();

        List<Ball> innBalls = ballRepository.findByInningsIdOrderBySequenceNumberAsc(inn.getId());

        BallOutcome outcome = outcomeGenerator.nextOutcome();
        int overNumber = (inn.getLegalBalls() / 6) + 1;
        int ballInOver = outcome.isLegalDelivery() ? (inn.getLegalBalls() % 6) + 1 : (inn.getLegalBalls() % 6);

        Long strikerId = inn.getStrikerPlayerId();
        Long nonStrikerId = inn.getNonStrikerPlayerId();
        Long bowlerId = inn.getCurrentBowlerId();

        Player batter = playerMap.get(strikerId);
        Player bowler = playerMap.get(bowlerId);

        long sequenceNumber = state.getNextSequenceNumber();
        state.setNextSequenceNumber(sequenceNumber + 1);

        String commentary = templateService.buildTemplate(
                overNumber, ballInOver,
                bowler != null ? bowler.getName() : "Bowler",
                batter != null ? batter.getName() : "Batter",
                outcome
        );

        Long wicketPlayerId = outcome.isWicket() ? strikerId : null;
        Ball ball = new Ball(
                sequenceNumber, match.getId(), inn.getId(),
                overNumber, ballInOver,
                strikerId, nonStrikerId, bowlerId,
                outcome, wicketPlayerId, commentary
        );
        ballRepository.save(ball);

        // Update innings totals
        inn.setTotalRuns(inn.getTotalRuns() + outcome.getTotalRuns());
        if (outcome == BallOutcome.WIDE) inn.setExtrasWides(inn.getExtrasWides() + 1);
        if (outcome == BallOutcome.NO_BALL) inn.setExtrasNoballs(inn.getExtrasNoballs() + 1);
        if (outcome.isLegalDelivery()) inn.setLegalBalls(inn.getLegalBalls() + 1);
        if (outcome.isWicket()) inn.setWickets(inn.getWickets() + 1);

        // Strike rotation for odd runs off the bat
        if (outcome.getRunsOffBat() % 2 == 1) {
            swapStrike(inn);
        }

        // Bring in next batter on wicket
        if (outcome.isWicket() && inn.getWickets() < MAX_WICKETS) {
            int nextIndex = inn.getWickets() + 1; // 0-based: after 1st wicket, battingOrder #3 (index 2) enters
            if (nextIndex < battingSquad.size()) {
                inn.setStrikerPlayerId(battingSquad.get(nextIndex).getId());
            }
        }

        boolean overJustCompleted = outcome.isLegalDelivery() && inn.getLegalBalls() % 6 == 0;
        boolean chaseSucceeded = inn.getInningsNumber() == 2
                && match.getTargetRuns() != null
                && inn.getTotalRuns() >= match.getTargetRuns();
        boolean inningsEnded = inn.getLegalBalls() >= MAX_LEGAL_BALLS
                || inn.getWickets() >= MAX_WICKETS
                || chaseSucceeded;

        if (overJustCompleted && !inningsEnded) {
            swapStrike(inn);
            inn.setLastBowlerId(bowlerId);
            Long nextBowlerId = pickNextBowler(bowlingSquad, innBalls, ball, bowlerId);
            inn.setCurrentBowlerId(nextBowlerId);
        }

        inningsRepository.save(inn);

        BallDto ballDto = matchService.toBallDto(ball, inn.getInningsNumber(), playerMap);
        LiveMatchDto liveDto = matchService.buildLiveMatchDto(match, state);
        eventPublisher.publishEvent(new BallDeliveredEvent(ballDto, liveDto));

        if (overJustCompleted && !inningsEnded) {
            eventPublisher.publishEvent(new OverCompletedEvent(match.getId(), inn.getId(), inn.getInningsNumber(), overNumber));
        }

        if (inningsEnded) {
            finishInnings(state, match, inn, overJustCompleted, overNumber);
        }
    }

    private void finishInnings(SimulatorState state, MatchEntity match, Innings inn, boolean overCompleted, int lastOverNumber) {
        inn.setStatus(MatchStatus.COMPLETED);
        inningsRepository.save(inn);

        if (overCompleted) {
            eventPublisher.publishEvent(new OverCompletedEvent(match.getId(), inn.getId(), inn.getInningsNumber(), lastOverNumber));
        }

        if (inn.getInningsNumber() == 1) {
            int target = inn.getTotalRuns() + 1;
            match.setTargetRuns(target);
            match.setStatus(MatchStatus.INNINGS_BREAK);
            state.setPhase(SimulatorPhase.INNINGS_BREAK);
            state.setPhaseUntil(Instant.now().plus(INNINGS_BREAK_DURATION));
            eventPublisher.publishEvent(new InningsEndedEvent(match.getId(), inn.getId(), 1, inn.getTotalRuns(), inn.getWickets(), target));
        } else {
            Innings inn1 = inningsRepository.findByMatchIdAndInningsNumber(match.getId(), 1).orElseThrow();
            String resultText;
            String winner = null;
            if (inn.getTotalRuns() >= match.getTargetRuns()) {
                int wicketsLeft = MAX_WICKETS - inn.getWickets();
                winner = inn.getBattingTeam();
                resultText = winner + " won by " + wicketsLeft + " wicket" + (wicketsLeft == 1 ? "" : "s");
            } else if (inn.getTotalRuns() == inn1.getTotalRuns()) {
                resultText = "Match tied!";
            } else {
                int runsMargin = inn1.getTotalRuns() - inn.getTotalRuns();
                winner = inn1.getBattingTeam();
                resultText = winner + " won by " + runsMargin + " run" + (runsMargin == 1 ? "" : "s");
            }
            match.setWinnerTeam(winner);
            match.setResultText(resultText);
            match.setStatus(MatchStatus.COMPLETED);
            match.setEndedAt(Instant.now());
            state.setPhase(SimulatorPhase.MATCH_BREAK);
            state.setPhaseUntil(Instant.now().plus(MATCH_BREAK_DURATION));
            eventPublisher.publishEvent(new InningsEndedEvent(match.getId(), inn.getId(), 2, inn.getTotalRuns(), inn.getWickets(), match.getTargetRuns()));
            eventPublisher.publishEvent(new MatchEndedEvent(match.getId(), resultText, winner));
        }

        matchRepository.save(match);
        publishStatus(state);
    }

    private void swapStrike(Innings inn) {
        Long temp = inn.getStrikerPlayerId();
        inn.setStrikerPlayerId(inn.getNonStrikerPlayerId());
        inn.setNonStrikerPlayerId(temp);
    }

    private Long pickNextBowler(List<Player> bowlers, List<Ball> existingBalls, Ball latestBall, Long previousBowlerId) {
        Map<Long, Integer> legalCounts = new HashMap<>();
        for (Ball b : existingBalls) {
            if (b.isLegalDelivery()) {
                legalCounts.merge(b.getBowlerId(), 1, Integer::sum);
            }
        }
        if (latestBall.isLegalDelivery()) {
            legalCounts.merge(latestBall.getBowlerId(), 1, Integer::sum);
        }

        return bowlers.stream()
                .filter(p -> !Objects.equals(p.getId(), previousBowlerId))
                .filter(p -> legalCounts.getOrDefault(p.getId(), 0) < MAX_BOWLER_LEGAL_BALLS)
                .min(Comparator.comparingInt(p -> legalCounts.getOrDefault(p.getId(), 0)))
                .map(Player::getId)
                .orElse(previousBowlerId);
    }

    private MatchEntity createNewMatch(SimulatorState state, Instant now) {
        matchRepository.findByPublicId(MatchService.DEMO_PUBLIC_ID).ifPresent(old -> {
            old.setPublicId(null);
            // Flush now: the IDENTITY insert below runs immediately and would clash on public_id
            matchRepository.saveAndFlush(old);
        });

        MatchEntity match = new MatchEntity(MatchService.DEMO_PUBLIC_ID, DEFAULT_TEAM_A, DEFAULT_TEAM_B, MatchStatus.PRE_INNINGS);
        match = matchRepository.save(match);

        List<Player> players = playerRepository.saveAll(squadFactory.createDefaultSquads(match.getId(), DEFAULT_TEAM_A, DEFAULT_TEAM_B));
        List<Player> teamAPlayers = players.stream().filter(p -> p.getTeamName().equals(DEFAULT_TEAM_A))
                .sorted(Comparator.comparingInt(Player::getBattingOrder)).toList();
        List<Player> teamBPlayers = players.stream().filter(p -> p.getTeamName().equals(DEFAULT_TEAM_B))
                .sorted(Comparator.comparingInt(Player::getBattingOrder)).toList();

        Innings inn1 = new Innings(match.getId(), 1, DEFAULT_TEAM_A, DEFAULT_TEAM_B);
        inn1.setStrikerPlayerId(teamAPlayers.get(0).getId());
        inn1.setNonStrikerPlayerId(teamAPlayers.get(1).getId());
        inn1.setCurrentBowlerId(firstBowlerId(teamBPlayers));
        inningsRepository.save(inn1);

        Innings inn2 = new Innings(match.getId(), 2, DEFAULT_TEAM_B, DEFAULT_TEAM_A);
        inn2.setStrikerPlayerId(teamBPlayers.get(0).getId());
        inn2.setNonStrikerPlayerId(teamBPlayers.get(1).getId());
        inn2.setCurrentBowlerId(firstBowlerId(teamAPlayers));
        inningsRepository.save(inn2);

        state.setCurrentMatchId(match.getId());
        state.setPhase(SimulatorPhase.PRE_INNINGS_WINDOW);
        state.setPhaseUntil(now.plus(PRE_INNINGS_WINDOW));
        state.setUpdatedAt(now);
        simulatorStateRepository.save(state);

        eventPublisher.publishEvent(new MatchResetEvent(match.getId(), DEFAULT_TEAM_A, DEFAULT_TEAM_B));
        publishStatus(state);
        log.info("Created new demo match id={} ({} vs {})", match.getId(), DEFAULT_TEAM_A, DEFAULT_TEAM_B);
        return match;
    }

    private Long firstBowlerId(List<Player> team) {
        return team.stream()
                .filter(Player::isCanBowl)
                .max(Comparator.comparingInt(Player::getBattingOrder))
                .orElse(team.get(team.size() - 1))
                .getId();
    }

    @Transactional
    public SimulatorStatusDto start() {
        SimulatorState state = simulatorStateRepository.findSingletonForUpdate()
                .orElseThrow(() -> new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Simulator state missing"));
        state.setStatus(SimulatorStatus.RUNNING);
        if (state.getTickIntervalMs() <= 0 || state.getTickIntervalMs() > 3000) {
            state.setTickIntervalMs(Math.min(defaultIntervalMs, 3000));
        }
        if (state.getCurrentMatchId() == null) {
            createNewMatch(state, Instant.now());
        }
        state.setUpdatedAt(Instant.now());
        simulatorStateRepository.save(state);
        SimulatorStatusDto dto = toStatusDto(state);
        publishStatus(state);
        return dto;
    }

    @Transactional
    public SimulatorStatusDto pause() {
        SimulatorState state = simulatorStateRepository.findSingletonForUpdate()
                .orElseThrow(() -> new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Simulator state missing"));
        state.setStatus(SimulatorStatus.PAUSED);
        state.setUpdatedAt(Instant.now());
        simulatorStateRepository.save(state);
        publishStatus(state);
        return toStatusDto(state);
    }

    @Transactional
    public SimulatorStatusDto resume() {
        return start();
    }

    @Transactional
    public SimulatorStatusDto reset() {
        SimulatorState state = simulatorStateRepository.findSingletonForUpdate()
                .orElseThrow(() -> new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Simulator state missing"));
        createNewMatch(state, Instant.now());
        state.setStatus(SimulatorStatus.RUNNING);
        simulatorStateRepository.save(state);
        publishStatus(state);
        return toStatusDto(state);
    }

    @Transactional
    public SimulatorStatusDto updateSpeed(int intervalMs) {
        if (intervalMs < 500 || intervalMs > 3000) {
            throw new AppException(HttpStatus.BAD_REQUEST, "intervalMs must be between 500 and 3000");
        }
        SimulatorState state = simulatorStateRepository.findSingletonForUpdate()
                .orElseThrow(() -> new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Simulator state missing"));
        state.setTickIntervalMs(intervalMs);
        state.setUpdatedAt(Instant.now());
        simulatorStateRepository.save(state);
        publishStatus(state);
        return toStatusDto(state);
    }

    private SimulatorStatusDto toStatusDto(SimulatorState s) {
        return new SimulatorStatusDto(
                s.getStatus().name(),
                s.getPhase().name(),
                s.getTickIntervalMs(),
                s.getCurrentMatchId(),
                s.getNextSequenceNumber()
        );
    }

    private void publishStatus(SimulatorState state) {
        eventPublisher.publishEvent(new SimulatorStatusEvent(toStatusDto(state)));
    }
}
