package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.MatchDtos.BallDto;
import com.krikbuzz.live.dto.MatchDtos.LiveMatchDto;
import com.krikbuzz.live.dto.MatchDtos.SimulatorStatusDto;

public class MatchEvents {

    public record BallDeliveredEvent(BallDto ball, LiveMatchDto scoreboard) {}

    public record OverCompletedEvent(Long matchId, Long inningsId, int inningsNumber, int overNumber) {}

    public record InningsEndedEvent(Long matchId, Long inningsId, int inningsNumber, int totalRuns, int wickets, Integer targetRuns) {}

    public record MatchEndedEvent(Long matchId, String resultText, String winnerTeam) {}

    public record MatchResetEvent(Long newMatchId, String teamA, String teamB) {}

    public record SimulatorStatusEvent(SimulatorStatusDto status) {}
}
