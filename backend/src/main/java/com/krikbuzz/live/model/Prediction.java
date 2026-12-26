package com.krikbuzz.live.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "predictions")
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "match_id", nullable = false)
    private Long matchId;

    @Column(name = "innings_id", nullable = false)
    private Long inningsId;

    @Column(name = "over_number", nullable = false)
    private int overNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "predicted_bucket", nullable = false, length = 1)
    private PredictionBucket predictedBucket;

    @Column(name = "actual_runs")
    private Integer actualRuns;

    @Enumerated(EnumType.STRING)
    @Column(name = "actual_bucket", length = 1)
    private PredictionBucket actualBucket;

    @Column(name = "points_awarded", nullable = false)
    private int pointsAwarded = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PredictionStatus status = PredictionStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "settled_at")
    private Instant settledAt;

    public Prediction() {}

    public Prediction(Long userId, Long matchId, Long inningsId, int overNumber, PredictionBucket predictedBucket) {
        this.userId = userId;
        this.matchId = matchId;
        this.inningsId = inningsId;
        this.overNumber = overNumber;
        this.predictedBucket = predictedBucket;
        this.status = PredictionStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getMatchId() { return matchId; }
    public Long getInningsId() { return inningsId; }
    public int getOverNumber() { return overNumber; }
    public PredictionBucket getPredictedBucket() { return predictedBucket; }
    public Integer getActualRuns() { return actualRuns; }
    public PredictionBucket getActualBucket() { return actualBucket; }
    public int getPointsAwarded() { return pointsAwarded; }
    public PredictionStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getSettledAt() { return settledAt; }

    public void setActualRuns(Integer actualRuns) { this.actualRuns = actualRuns; }
    public void setActualBucket(PredictionBucket actualBucket) { this.actualBucket = actualBucket; }
    public void setPointsAwarded(int pointsAwarded) { this.pointsAwarded = pointsAwarded; }
    public void setStatus(PredictionStatus status) { this.status = status; }
    public void setSettledAt(Instant settledAt) { this.settledAt = settledAt; }
}
