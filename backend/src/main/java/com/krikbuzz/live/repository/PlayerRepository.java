package com.krikbuzz.live.repository;

import com.krikbuzz.live.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    List<Player> findByMatchIdAndTeamNameOrderByBattingOrderAsc(Long matchId, String teamName);
    List<Player> findByMatchIdOrderByTeamNameAscBattingOrderAsc(Long matchId);
}
