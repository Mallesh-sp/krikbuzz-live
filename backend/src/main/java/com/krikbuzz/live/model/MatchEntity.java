package com.krikbuzz.live.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "matches")
public class MatchEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", unique = true, length = 50)
    private String publicId;

    @Column(name = "team_a", nullable = false, length = 60)
    private String teamA;

    @Column(name = "team_b", nullable = false, length = 60)
    private String teamB;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MatchStatus status = MatchStatus.SCHEDULED;

    @Column(name = "current_innings_number", nullable = false)
    private int currentInningsNumber = 1;

    @Column(name = "target_runs")
    private Integer targetRuns;

    @Column(name = "result_text", length = 255)
    private String resultText;

    @Column(name = "winner_team", length = 60)
    private String winnerTeam;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt = Instant.now();

    @Column(name = "ended_at")
    private Instant endedAt;

    public MatchEntity() {}

    public MatchEntity(String publicId, String teamA, String teamB, MatchStatus status) {
        this.publicId = publicId;
        this.teamA = teamA;
        this.teamB = teamB;
        this.status = status;
        this.currentInningsNumber = 1;
        this.startedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getPublicId() { return publicId; }
    public String getTeamA() { return teamA; }
    public String getTeamB() { return teamB; }
    public MatchStatus getStatus() { return status; }
    public int getCurrentInningsNumber() { return currentInningsNumber; }
    public Integer getTargetRuns() { return targetRuns; }
    public String getResultText() { return resultText; }
    public String getWinnerTeam() { return winnerTeam; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getEndedAt() { return endedAt; }

    public void setPublicId(String publicId) { this.publicId = publicId; }
    public void setStatus(MatchStatus status) { this.status = status; }
    public void setCurrentInningsNumber(int currentInningsNumber) { this.currentInningsNumber = currentInningsNumber; }
    public void setTargetRuns(Integer targetRuns) { this.targetRuns = targetRuns; }
    public void setResultText(String resultText) { this.resultText = resultText; }
    public void setWinnerTeam(String winnerTeam) { this.winnerTeam = winnerTeam; }
    public void setEndedAt(Instant endedAt) { this.endedAt = endedAt; }
}
