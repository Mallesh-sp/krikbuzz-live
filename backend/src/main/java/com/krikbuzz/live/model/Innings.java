package com.krikbuzz.live.model;

import jakarta.persistence.*;

@Entity
@Table(name = "innings")
public class Innings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "match_id", nullable = false)
    private Long matchId;

    @Column(name = "innings_number", nullable = false)
    private int inningsNumber;

    @Column(name = "batting_team", nullable = false, length = 60)
    private String battingTeam;

    @Column(name = "bowling_team", nullable = false, length = 60)
    private String bowlingTeam;

    @Column(name = "total_runs", nullable = false)
    private int totalRuns = 0;

    @Column(nullable = false)
    private int wickets = 0;

    @Column(name = "legal_balls", nullable = false)
    private int legalBalls = 0;

    @Column(name = "extras_wides", nullable = false)
    private int extrasWides = 0;

    @Column(name = "extras_noballs", nullable = false)
    private int extrasNoballs = 0;

    @Column(name = "striker_player_id")
    private Long strikerPlayerId;

    @Column(name = "non_striker_player_id")
    private Long nonStrikerPlayerId;

    @Column(name = "current_bowler_id")
    private Long currentBowlerId;

    @Column(name = "last_bowler_id")
    private Long lastBowlerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MatchStatus status = MatchStatus.PRE_INNINGS;

    public Innings() {}

    public Innings(Long matchId, int inningsNumber, String battingTeam, String bowlingTeam) {
        this.matchId = matchId;
        this.inningsNumber = inningsNumber;
        this.battingTeam = battingTeam;
        this.bowlingTeam = bowlingTeam;
        this.status = MatchStatus.PRE_INNINGS;
    }

    public Long getId() { return id; }
    public Long getMatchId() { return matchId; }
    public int getInningsNumber() { return inningsNumber; }
    public String getBattingTeam() { return battingTeam; }
    public String getBowlingTeam() { return bowlingTeam; }
    public int getTotalRuns() { return totalRuns; }
    public int getWickets() { return wickets; }
    public int getLegalBalls() { return legalBalls; }
    public int getExtrasWides() { return extrasWides; }
    public int getExtrasNoballs() { return extrasNoballs; }
    public Long getStrikerPlayerId() { return strikerPlayerId; }
    public Long getNonStrikerPlayerId() { return nonStrikerPlayerId; }
    public Long getCurrentBowlerId() { return currentBowlerId; }
    public Long getLastBowlerId() { return lastBowlerId; }
    public MatchStatus getStatus() { return status; }

    public void setTotalRuns(int totalRuns) { this.totalRuns = totalRuns; }
    public void setWickets(int wickets) { this.wickets = wickets; }
    public void setLegalBalls(int legalBalls) { this.legalBalls = legalBalls; }
    public void setExtrasWides(int extrasWides) { this.extrasWides = extrasWides; }
    public void setExtrasNoballs(int extrasNoballs) { this.extrasNoballs = extrasNoballs; }
    public void setStrikerPlayerId(Long strikerPlayerId) { this.strikerPlayerId = strikerPlayerId; }
    public void setNonStrikerPlayerId(Long nonStrikerPlayerId) { this.nonStrikerPlayerId = nonStrikerPlayerId; }
    public void setCurrentBowlerId(Long currentBowlerId) { this.currentBowlerId = currentBowlerId; }
    public void setLastBowlerId(Long lastBowlerId) { this.lastBowlerId = lastBowlerId; }
    public void setStatus(MatchStatus status) { this.status = status; }

    public String formatOvers() {
        return (legalBalls / 6) + "." + (legalBalls % 6);
    }

    public double calculateCrr() {
        if (legalBalls == 0) return 0.0;
        return Math.round(((double) totalRuns / (legalBalls / 6.0)) * 100.0) / 100.0;
    }
}
