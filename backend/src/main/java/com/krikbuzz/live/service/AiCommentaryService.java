package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.MatchDtos.BallDto;
import com.krikbuzz.live.model.Ball;
import com.krikbuzz.live.model.CommentarySource;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.service.MatchEvents.BallDeliveredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Optional;
import java.util.Set;

@Service
public class AiCommentaryService {

    private static final Logger log = LoggerFactory.getLogger(AiCommentaryService.class);
    private static final Set<String> KEY_EVENTS = Set.of("FOUR", "SIX", "WICKET");

    private static final String COMMENTARY_SYSTEM_PROMPT =
            "You are a concise cricket broadcast scorer. Write EXACTLY ONE short sentence for the delivery. " +
            "Use ONLY the provided facts. Do NOT invent shot direction, fielders, pitch location, " +
            "weather, or crowd reactions.";

    private final GeminiService geminiService;
    private final BallRepository ballRepository;
    private final MatchEventBroadcaster broadcaster;

    public AiCommentaryService(
            GeminiService geminiService,
            BallRepository ballRepository,
            MatchEventBroadcaster broadcaster
    ) {
        this.geminiService = geminiService;
        this.ballRepository = ballRepository;
        this.broadcaster = broadcaster;
    }

    @Async("aiCommentaryExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onBallDelivered(BallDeliveredEvent event) {
        BallDto ball = event.ball();
        if (!KEY_EVENTS.contains(ball.outcome())) {
            return;
        }
        if (!geminiService.isConfigured()) {
            return;
        }

        String facts = String.format(
                "Over %d.%d | Bowler: %s | Batter: %s | Outcome: %s | Runs added: %d | Score: %d/%d",
                ball.overNumber() - 1,
                ball.ballInOver(),
                ball.bowlerName(),
                ball.batterName(),
                ball.outcome(),
                ball.totalRuns(),
                event.scoreboard().runs(),
                event.scoreboard().wickets()
        );

        Optional<String> aiLine = geminiService.generateText(COMMENTARY_SYSTEM_PROMPT, facts);
        if (aiLine.isEmpty()) {
            return;
        }

        String cleaned = aiLine.get().replaceAll("\\s+", " ").trim();
        Optional<Ball> entityOpt = ballRepository.findById(ball.id());
        if (entityOpt.isPresent()) {
            Ball entity = entityOpt.get();
            entity.setCommentaryText(cleaned);
            entity.setCommentarySource(CommentarySource.AI);
            ballRepository.save(entity);
            broadcaster.broadcastCommentaryUpdated(ball.sequenceNumber(), ball.id(), cleaned);
            log.debug("Updated AI commentary for seq={}", ball.sequenceNumber());
        }
    }
}
