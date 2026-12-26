package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.MatchDtos.BallDto;
import com.krikbuzz.live.dto.MatchDtos.LiveMatchDto;
import com.krikbuzz.live.dto.MatchDtos.ScorecardDto;
import com.krikbuzz.live.exception.AppException;
import com.krikbuzz.live.model.*;
import com.krikbuzz.live.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MatchService {

    public static final String DEMO_PUBLIC_ID = "demo";

    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;
    private final PlayerRepository playerRepository;
    private final BallRepository ballRepository;
    private final SimulatorStateRepository simulatorStateRepository;
    private final ScorecardService scorecardService;

    public MatchService(
            MatchRepository matchRepository,
            InningsRepository inningsRepository,
            PlayerRepository playerRepository,
            BallRepository ballRepository,
            SimulatorStateRepository simulatorStateRepository,
            ScorecardService scorecardService
    ) {
        this.matchRepository = matchRepository;
        this.inningsRepository = inningsRepository;
        this.playerRepository = playerRepository;
        this.ballRepository = ballRepository;
        this.simulatorStateRepository = simulatorStateRepository;
        this.scorecardService = scorecardService;
    }

    public MatchEntity getActiveDemoMatch() {
        return matchRepository.findByPublicId(DEMO_PUBLIC_ID)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "No active demo match found. Start the simulator as ADMIN."));
    }

    @Transactional(readOnly = true)
    public LiveMatchDto getLiveMatch() {
        MatchEntity match = getActiveDemoMatch();
        SimulatorState sim = simulatorStateRepository.findById(1).orElse(new SimulatorState());
        return buildLiveMatchDto(match, sim);
    }

    @Transactional(readOnly = true)
    public LiveMatchDto buildLiveMatchDto(MatchEntity match, SimulatorState sim) {
        Innings inn = inningsRepository.findByMatchIdAndInningsNumber(match.getId(), match.getCurrentInningsNumber())
                .orElseThrow(() -> new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Active innings missing"));

        Map<Long, Player> playerMap = playerRepository.findByMatchIdOrderByTeamNameAscBattingOrderAsc(match.getId())
                .stream()
                .collect(Collectors.toMap(Player::getId, Function.identity()));

        List<Ball> innBalls = ballRepository.findByInningsIdOrderBySequenceNumberAsc(inn.getId());

        Integer target = match.getTargetRuns();
        Double rrr = null;
        Integer runsNeeded = null;
        Integer ballsRemaining = null;
        if (target != null && inn.getInningsNumber() == 2) {
            runsNeeded = Math.max(0, target - inn.getTotalRuns());
            ballsRemaining = Math.max(0, 120 - inn.getLegalBalls());
            if (ballsRemaining > 0) {
                rrr = Math.round(((runsNeeded * 6.0) / ballsRemaining) * 100.0) / 100.0;
            }
        }

        int currentOverNumber = (inn.getLegalBalls() / 6) + 1;
        Integer predictionOpenOver = null;
        if (sim.getPhase() == SimulatorPhase.PRE_INNINGS_WINDOW) {
            predictionOpenOver = 1;
        } else if (match.getStatus() == MatchStatus.LIVE && currentOverNumber < 20) {
            predictionOpenOver = currentOverNumber + 1;
        }

        return new LiveMatchDto(
                DEMO_PUBLIC_ID,
                match.getId(),
                match.getTeamA(),
                match.getTeamB(),
                match.getStatus().name(),
                inn.getInningsNumber(),
                inn.getBattingTeam(),
                inn.getBowlingTeam(),
                inn.getTotalRuns(),
                inn.getWickets(),
                inn.getLegalBalls(),
                inn.formatOvers(),
                inn.calculateCrr(),
                target,
                rrr,
                runsNeeded,
                ballsRemaining,
                currentOverNumber,
                predictionOpenOver,
                match.getResultText(),
                match.getWinnerTeam(),
                sim.getStatus().name(),
                sim.getPhase().name(),
                sim.getTickIntervalMs(),
                Math.max(0, sim.getNextSequenceNumber() - 1),
                scorecardService.buildCreaseBatters(inn, innBalls, playerMap),
                scorecardService.buildCurrentBowler(inn, innBalls, playerMap)
        );
    }

    @Transactional(readOnly = true)
    public ScorecardDto getScorecard() {
        MatchEntity match = getActiveDemoMatch();
        return scorecardService.buildScorecard(match);
    }

    @Transactional(readOnly = true)
    public List<BallDto> getBallsAfter(long afterSequence, int limit) {
        MatchEntity match = getActiveDemoMatch();
        int safeLimit = Math.max(1, Math.min(limit, 200));
        Map<Long, Player> playerMap = playerRepository.findByMatchIdOrderByTeamNameAscBattingOrderAsc(match.getId())
                .stream()
                .collect(Collectors.toMap(Player::getId, Function.identity()));
        Map<Long, Integer> inningsNumMap = inningsRepository.findByMatchIdOrderByInningsNumberAsc(match.getId())
                .stream()
                .collect(Collectors.toMap(Innings::getId, Innings::getInningsNumber));

        return ballRepository.findByMatchIdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc(
                        match.getId(), afterSequence, PageRequest.of(0, safeLimit)
                ).stream()
                .map(b -> toBallDto(b, inningsNumMap.getOrDefault(b.getInningsId(), 1), playerMap))
                .toList();
    }

    public BallDto toBallDto(Ball b, int inningsNumber, Map<Long, Player> playerMap) {
        Player batter = playerMap.get(b.getBatterId());
        Player bowler = playerMap.get(b.getBowlerId());
        return new BallDto(
                b.getId(),
                b.getSequenceNumber(),
                b.getMatchId(),
                inningsNumber,
                b.getOverNumber(),
                b.getBallInOver(),
                b.getOutcome().name(),
                b.getRunsOffBat(),
                b.getExtraRuns(),
                b.getTotalRuns(),
                b.isLegalDelivery(),
                b.isWicket(),
                batter != null ? batter.getName() : "Unknown",
                bowler != null ? bowler.getName() : "Unknown",
                b.getCommentaryText(),
                b.getCommentarySource().name(),
                b.getCreatedAt()
        );
    }
}
