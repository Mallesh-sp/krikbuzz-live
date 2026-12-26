package com.krikbuzz.live.service;

import com.krikbuzz.live.service.MatchEvents.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class MatchEventBroadcaster {

    public static final String TOPIC_MATCH_DEMO = "/topic/match/demo";
    public static final String TOPIC_LEADERBOARD_DEMO = "/topic/match/demo/leaderboard";
    public static final String TOPIC_CHAT_DEMO = "/topic/match/demo/chat";

    private final SimpMessagingTemplate messagingTemplate;

    public MatchEventBroadcaster(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBallDelivered(BallDeliveredEvent event) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "BALL_DELIVERED");
        payload.put("sequenceNumber", event.ball().sequenceNumber());
        payload.put("ball", event.ball());
        payload.put("scoreboard", event.scoreboard());
        messagingTemplate.convertAndSend(TOPIC_MATCH_DEMO, payload);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onInningsEnded(InningsEndedEvent event) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "INNINGS_ENDED");
        payload.put("matchId", event.matchId());
        payload.put("inningsNumber", event.inningsNumber());
        payload.put("totalRuns", event.totalRuns());
        payload.put("wickets", event.wickets());
        payload.put("targetForNextInnings", event.targetRuns());
        messagingTemplate.convertAndSend(TOPIC_MATCH_DEMO, payload);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMatchEnded(MatchEndedEvent event) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "MATCH_ENDED");
        payload.put("matchId", event.matchId());
        payload.put("resultText", event.resultText());
        payload.put("winnerTeam", event.winnerTeam());
        messagingTemplate.convertAndSend(TOPIC_MATCH_DEMO, payload);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMatchReset(MatchResetEvent event) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "MATCH_RESET");
        payload.put("newInternalMatchId", event.newMatchId());
        payload.put("teamA", event.teamA());
        payload.put("teamB", event.teamB());
        messagingTemplate.convertAndSend(TOPIC_MATCH_DEMO, payload);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSimulatorStatus(SimulatorStatusEvent event) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "SIMULATOR_STATUS");
        payload.put("status", event.status());
        messagingTemplate.convertAndSend(TOPIC_MATCH_DEMO, payload);
    }

    public void broadcastCommentaryUpdated(long sequenceNumber, Long ballId, String commentaryText) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "COMMENTARY_UPDATED");
        payload.put("sequenceNumber", sequenceNumber);
        payload.put("ballId", ballId);
        payload.put("commentaryText", commentaryText);
        payload.put("commentarySource", "AI");
        messagingTemplate.convertAndSend(TOPIC_MATCH_DEMO, payload);
    }

    public void broadcastLeaderboardUpdated(int inningsNumber, int settledOverNumber, int actualRuns, String actualBucket, Object topEntries) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "LEADERBOARD_UPDATED");
        payload.put("inningsNumber", inningsNumber);
        payload.put("settledOverNumber", settledOverNumber);
        payload.put("actualRuns", actualRuns);
        payload.put("actualBucket", actualBucket);
        payload.put("topEntries", topEntries);
        messagingTemplate.convertAndSend(TOPIC_LEADERBOARD_DEMO, payload);
    }

    public void broadcastChatMessage(Object chatMessageDto) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "CHAT_MESSAGE");
        payload.put("message", chatMessageDto);
        messagingTemplate.convertAndSend(TOPIC_CHAT_DEMO, payload);
    }
}
