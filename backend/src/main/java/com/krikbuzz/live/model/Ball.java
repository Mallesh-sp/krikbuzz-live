package com.krikbuzz.live.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "balls")
public class Ball {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sequence_number", nullable = false, unique = true)
    private long sequenceNumber;

    @Column(name = "match_id", nullable = false)
    private Long matchId;

    @Column(name = "innings_id", nullable = false)
    private Long inningsId;

    @Column(name = "over_number", nullable = false)
    private int overNumber;

    @Column(name = "ball_in_over", nullable = false)
    private int ballInOver;

    @Column(name = "batter_id", nullable = false)
    private Long batterId;

    @Column(name = "non_striker_id", nullable = false)
    private Long nonStrikerId;

    @Column(name = "bowler_id", nullable = false)
    private Long bowlerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BallOutcome outcome;

    @Column(name = "runs_off_bat", nullable = false)
    private int runsOffBat;

    @Column(name = "extra_runs", nullable = false)
    private int extraRuns;

    @Column(name = "total_runs", nullable = false)
    private int totalRuns;

    @Column(name = "is_legal_delivery", nullable = false)
    private boolean legalDelivery;

    @Column(name = "is_wicket", nullable = false)
    private boolean wicket;

    @Column(name = "wicket_player_id")
    private Long wicketPlayerId;

    @Column(name = "commentary_text", nullable = false, columnDefinition = "TEXT")
    private String commentaryText;

    @Enumerated(EnumType.STRING)
    @Column(name = "commentary_source", nullable = false, length = 20)
    private CommentarySource commentarySource = CommentarySource.TEMPLATE;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Ball() {}

    public Ball(long sequenceNumber, Long matchId, Long inningsId, int overNumber, int ballInOver,
                Long batterId, Long nonStrikerId, Long bowlerId, BallOutcome outcome,
                Long wicketPlayerId, String commentaryText) {
        this.sequenceNumber = sequenceNumber;
        this.matchId = matchId;
        this.inningsId = inningsId;
        this.overNumber = overNumber;
        this.ballInOver = ballInOver;
        this.batterId = batterId;
        this.nonStrikerId = nonStrikerId;
        this.bowlerId = bowlerId;
        this.outcome = outcome;
        this.runsOffBat = outcome.getRunsOffBat();
        this.extraRuns = outcome.getExtraRuns();
        this.totalRuns = outcome.getTotalRuns();
        this.legalDelivery = outcome.isLegalDelivery();
        this.wicket = outcome.isWicket();
        this.wicketPlayerId = wicketPlayerId;
        this.commentaryText = commentaryText;
        this.commentarySource = CommentarySource.TEMPLATE;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public long getSequenceNumber() { return sequenceNumber; }
    public Long getMatchId() { return matchId; }
    public Long getInningsId() { return inningsId; }
    public int getOverNumber() { return overNumber; }
    public int getBallInOver() { return ballInOver; }
    public Long getBatterId() { return batterId; }
    public Long getNonStrikerId() { return nonStrikerId; }
    public Long getBowlerId() { return bowlerId; }
    public BallOutcome getOutcome() { return outcome; }
    public int getRunsOffBat() { return runsOffBat; }
    public int getExtraRuns() { return extraRuns; }
    public int getTotalRuns() { return totalRuns; }
    public boolean isLegalDelivery() { return legalDelivery; }
    public boolean isWicket() { return wicket; }
    public Long getWicketPlayerId() { return wicketPlayerId; }
    public String getCommentaryText() { return commentaryText; }
    public CommentarySource getCommentarySource() { return commentarySource; }
    public Instant getCreatedAt() { return createdAt; }

    public void setCommentaryText(String commentaryText) { this.commentaryText = commentaryText; }
    public void setCommentarySource(CommentarySource commentarySource) { this.commentarySource = commentarySource; }
}
