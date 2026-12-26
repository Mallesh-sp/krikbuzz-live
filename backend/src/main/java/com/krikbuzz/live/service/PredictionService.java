package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.PredictionDtos.*;
import com.krikbuzz.live.exception.AppException;
import com.krikbuzz.live.model.*;
import com.krikbuzz.live.repository.*;
import com.krikbuzz.live.service.MatchEvents.InningsEndedEvent;
import com.krikbuzz.live.service.MatchEvents.OverCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class PredictionService {

    private static final Logger log = LoggerFactory.getLogger(PredictionService.class);

    private final PredictionRepository predictionRepository;
    private final UserRepository userRepository;
    private final InningsRepository inningsRepository;
    private final BallRepository ballRepository;
    private final SimulatorStateRepository simulatorStateRepository;
    private final MatchService matchService;
    private final PredictionScoringService scoringService;
    private final MatchEventBroadcaster broadcaster;

    public PredictionService(
            PredictionRepository predictionRepository,
            UserRepository userRepository,
            InningsRepository inningsRepository,
            BallRepository ballRepository,
            SimulatorStateRepository simulatorStateRepository,
            MatchService matchService,
            PredictionScoringService scoringService,
            MatchEventBroadcaster broadcaster
    ) {
        this.predictionRepository = predictionRepository;
        this.userRepository = userRepository;
        this.inningsRepository = inningsRepository;
        this.ballRepository = ballRepository;
        this.simulatorStateRepository = simulatorStateRepository;
        this.matchService = matchService;
        this.scoringService = scoringService;
        this.broadcaster = broadcaster;
    }

    @Transactional
    public PredictionDto placePrediction(String userEmail, CreatePredictionRequest request) {
        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "User not found"));

        MatchEntity match = matchService.getActiveDemoMatch();
        SimulatorState sim = simulatorStateRepository.findById(1).orElse(new SimulatorState());

        if (match.getStatus() == MatchStatus.COMPLETED) {
            throw new AppException(HttpStatus.CONFLICT, "Match is already completed");
        }
        if (request.inningsNumber() != match.getCurrentInningsNumber()) {
            throw new AppException(HttpStatus.CONFLICT, "Predictions are only open for the current innings");
        }

        Innings inn = inningsRepository.findByMatchIdAndInningsNumber(match.getId(), request.inningsNumber())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Innings not found"));

        // Server-side lock check (never trust client clock)
        boolean isPreInningsOpen = sim.getPhase() == SimulatorPhase.PRE_INNINGS_WINDOW
                && inn.getLegalBalls() == 0
                && request.overNumber() == 1;

        int currentOverNumber = (inn.getLegalBalls() / 6) + 1;
        boolean isFutureOverOpen = match.getStatus() == MatchStatus.LIVE
                && request.overNumber() > currentOverNumber
                && request.overNumber() <= 20;

        if (!isPreInningsOpen && !isFutureOverOpen) {
            throw new AppException(HttpStatus.CONFLICT, "Predictions for over " + request.overNumber() + " are locked");
        }

        if (predictionRepository.existsByUserIdAndInningsIdAndOverNumber(user.getId(), inn.getId(), request.overNumber())) {
            throw new AppException(HttpStatus.CONFLICT, "You already predicted over " + request.overNumber());
        }

        try {
            PredictionBucket bucket = PredictionBucket.valueOf(request.bucket());
            Prediction prediction = new Prediction(user.getId(), match.getId(), inn.getId(), request.overNumber(), bucket);
            Prediction saved = predictionRepository.saveAndFlush(prediction);
            return toDto(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new AppException(HttpStatus.CONFLICT, "You already predicted over " + request.overNumber());
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void onOverCompleted(OverCompletedEvent event) {
        List<Prediction> pending = predictionRepository.findPendingForSettlement(
                event.inningsId(), event.overNumber(), PredictionStatus.PENDING
        );

        List<Ball> overBalls = ballRepository.findByInningsIdAndOverNumberOrderBySequenceNumberAsc(
                event.inningsId(), event.overNumber()
        );
        int actualRuns = overBalls.stream().mapToInt(Ball::getTotalRuns).sum();
        PredictionBucket actualBucket = scoringService.bucketForRuns(actualRuns);
        Instant now = Instant.now();

        for (Prediction p : pending) {
            int points = scoringService.calculatePoints(p.getPredictedBucket(), actualBucket);
            p.setActualRuns(actualRuns);
            p.setActualBucket(actualBucket);
            p.setPointsAwarded(points);
            p.setStatus(PredictionStatus.SETTLED);
            p.setSettledAt(now);
            predictionRepository.save(p);

            if (points > 0) {
                userRepository.findById(p.getUserId()).ifPresent(u -> {
                    u.setTotalPoints(u.getTotalPoints() + points);
                    userRepository.save(u);
                });
            }
        }

        List<LeaderboardEntryDto> topEntries = buildTopEntries();
        broadcaster.broadcastLeaderboardUpdated(
                event.inningsNumber(), event.overNumber(), actualRuns, actualBucket.name(), topEntries
        );
        log.info("Settled {} predictions for innings {} over {} (runs={}, bucket={})",
                pending.size(), event.inningsNumber(), event.overNumber(), actualRuns, actualBucket);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void onInningsEnded(InningsEndedEvent event) {
        // Void any still-pending predictions whose over never completed
        List<Prediction> pending = predictionRepository.findAllPendingInInningsForVoid(
                event.inningsId(), PredictionStatus.PENDING
        );
        Instant now = Instant.now();
        for (Prediction p : pending) {
            p.setStatus(PredictionStatus.VOID);
            p.setPointsAwarded(0);
            p.setSettledAt(now);
            predictionRepository.save(p);
        }
        if (!pending.isEmpty()) {
            log.info("Voided {} incomplete-over predictions for innings {}", pending.size(), event.inningsId());
        }
    }

    @Transactional(readOnly = true)
    public List<PredictionDto> getMyPredictions(String userEmail) {
        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "User not found"));
        return predictionRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public LeaderboardResponse getLeaderboard(String userEmail) {
        List<LeaderboardEntryDto> topEntries = buildTopEntries();
        Integer userRank = null;
        Integer userPoints = null;

        if (userEmail != null) {
            User current = userRepository.findByEmailIgnoreCase(userEmail).orElse(null);
            if (current != null) {
                userPoints = current.getTotalPoints();
                for (LeaderboardEntryDto entry : topEntries) {
                    if (entry.userId().equals(current.getId())) {
                        userRank = entry.rank();
                        break;
                    }
                }
            }
        }
        return new LeaderboardResponse(topEntries, userRank, userPoints);
    }

    private List<LeaderboardEntryDto> buildTopEntries() {
        List<User> topUsers = userRepository.findTop20ByOrderByTotalPointsDescCreatedAtAsc();
        List<LeaderboardEntryDto> entries = new ArrayList<>();
        int rank = 1;
        for (User u : topUsers) {
            entries.add(new LeaderboardEntryDto(rank++, u.getId(), u.getUsername(), u.getTotalPoints()));
        }
        return entries;
    }

    private PredictionDto toDto(Prediction p) {
        return new PredictionDto(
                p.getId(),
                p.getMatchId(),
                p.getInningsId(),
                p.getOverNumber(),
                p.getPredictedBucket().name(),
                p.getActualRuns(),
                p.getActualBucket() != null ? p.getActualBucket().name() : null,
                p.getPointsAwarded(),
                p.getStatus().name(),
                p.getCreatedAt(),
                p.getSettledAt()
        );
    }
}
