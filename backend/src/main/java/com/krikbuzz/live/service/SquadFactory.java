package com.krikbuzz.live.service;

import com.krikbuzz.live.model.Player;
import com.krikbuzz.live.model.PlayerRole;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SquadFactory {

    public List<Player> createDefaultSquads(Long matchId, String teamA, String teamB) {
        List<Player> players = new ArrayList<>();
        players.addAll(buildTeam(matchId, teamA, List.of(
                spec("R. Sharma", 1, PlayerRole.BATTER, false),
                spec("Y. Jaiswal", 2, PlayerRole.BATTER, false),
                spec("V. Kohli", 3, PlayerRole.BATTER, false),
                spec("S. Yadav", 4, PlayerRole.BATTER, false),
                spec("R. Pant", 5, PlayerRole.WICKET_KEEPER, false),
                spec("H. Pandya", 6, PlayerRole.ALL_ROUNDER, true),
                spec("R. Jadeja", 7, PlayerRole.ALL_ROUNDER, true),
                spec("A. Patel", 8, PlayerRole.ALL_ROUNDER, true),
                spec("K. Yadav", 9, PlayerRole.BOWLER, true),
                spec("J. Bumrah", 10, PlayerRole.BOWLER, true),
                spec("A. Singh", 11, PlayerRole.BOWLER, true)
        )));

        players.addAll(buildTeam(matchId, teamB, List.of(
                spec("T. Head", 1, PlayerRole.BATTER, false),
                spec("M. Marsh", 2, PlayerRole.ALL_ROUNDER, true),
                spec("D. Warner", 3, PlayerRole.BATTER, false),
                spec("G. Maxwell", 4, PlayerRole.ALL_ROUNDER, true),
                spec("M. Stoinis", 5, PlayerRole.ALL_ROUNDER, true),
                spec("T. David", 6, PlayerRole.BATTER, false),
                spec("M. Wade", 7, PlayerRole.WICKET_KEEPER, false),
                spec("P. Cummins", 8, PlayerRole.BOWLER, true),
                spec("M. Starc", 9, PlayerRole.BOWLER, true),
                spec("A. Zampa", 10, PlayerRole.BOWLER, true),
                spec("J. Hazlewood", 11, PlayerRole.BOWLER, true)
        )));

        return players;
    }

    private List<Player> buildTeam(Long matchId, String teamName, List<PlayerSpec> specs) {
        return specs.stream()
                .map(s -> new Player(matchId, teamName, s.name(), s.order(), s.role(), s.canBowl()))
                .toList();
    }

    private PlayerSpec spec(String name, int order, PlayerRole role, boolean canBowl) {
        return new PlayerSpec(name, order, role, canBowl);
    }

    private record PlayerSpec(String name, int order, PlayerRole role, boolean canBowl) {}
}
