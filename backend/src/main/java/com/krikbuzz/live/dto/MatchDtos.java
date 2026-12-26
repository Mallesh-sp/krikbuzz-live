package com.krikbuzz.live.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.time.Instant;
import java.util.List;

public class MatchDtos {

    public record BatterSummaryDto(
            Long playerId,
            String name,
            int runs,
            int balls,
            int fours,
            int sixes,
            double strikeRate,
            boolean onStrike,
            boolean dismissed
    ) {}

    public record BowlerSummaryDto(
            Long playerId,
            String name,
            String overs,
            int runs,
            int wickets,
            double economy
    ) {}

    public record LiveMatchDto(
            String publicId,
            Long internalMatchId,
            String teamA,
            String teamB,
            String status,
            int inningsNumber,
            String battingTeam,
            String bowlingTeam,
            int runs,
            int wickets,
            int legalBalls,
            String oversDisplay,
            double crr,
            Integer target,
            Double rrr,
            Integer runsNeeded,
            Integer ballsRemaining,
            int currentOverNumber,
            Integer predictionOpenOver,
            String resultText,
            String winnerTeam,
            String simulatorStatus,
            String simulatorPhase,
            int tickIntervalMs,
            long latestSequenceNumber,
            List<BatterSummaryDto> batters,
            BowlerSummaryDto bowler
    ) {}

    public record InningsScorecardDto(
            int inningsNumber,
            String battingTeam,
            String bowlingTeam,
            int totalRuns,
            int wickets,
            String oversDisplay,
            int extrasWides,
            int extrasNoballs,
            List<BatterSummaryDto> batters,
            List<BowlerSummaryDto> bowlers
    ) {}

    public record ScorecardDto(
            String publicId,
            Long internalMatchId,
            String teamA,
            String teamB,
            String status,
            String resultText,
            List<InningsScorecardDto> innings
    ) {}

    public record BallDto(
            Long id,
            long sequenceNumber,
            Long matchId,
            int inningsNumber,
            int overNumber,
            int ballInOver,
            String outcome,
            int runsOffBat,
            int extraRuns,
            int totalRuns,
            boolean legalDelivery,
            boolean wicket,
            String batterName,
            String bowlerName,
            String commentaryText,
            String commentarySource,
            Instant createdAt
    ) {}

    public record SpeedUpdateRequest(
            @Min(value = 500, message = "Interval must be at least 500 ms")
            @Max(value = 3000, message = "Interval must not exceed 3000 ms")
            int intervalMs
    ) {}

    public record SimulatorStatusDto(
            String status,
            String phase,
            int tickIntervalMs,
            Long currentMatchId,
            long nextSequenceNumber
    ) {}
}
