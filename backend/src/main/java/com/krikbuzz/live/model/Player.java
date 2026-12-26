package com.krikbuzz.live.model;

import jakarta.persistence.*;

@Entity
@Table(name = "players")
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "match_id", nullable = false)
    private Long matchId;

    @Column(name = "team_name", nullable = false, length = 60)
    private String teamName;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "batting_order", nullable = false)
    private int battingOrder;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private PlayerRole role;

    @Column(name = "can_bowl", nullable = false)
    private boolean canBowl;

    public Player() {}

    public Player(Long matchId, String teamName, String name, int battingOrder, PlayerRole role, boolean canBowl) {
        this.matchId = matchId;
        this.teamName = teamName;
        this.name = name;
        this.battingOrder = battingOrder;
        this.role = role;
        this.canBowl = canBowl;
    }

    public Long getId() { return id; }
    public Long getMatchId() { return matchId; }
    public String getTeamName() { return teamName; }
    public String getName() { return name; }
    public int getBattingOrder() { return battingOrder; }
    public PlayerRole getRole() { return role; }
    public boolean isCanBowl() { return canBowl; }
}
