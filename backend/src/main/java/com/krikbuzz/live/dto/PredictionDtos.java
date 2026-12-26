package com.krikbuzz.live.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.Instant;
import java.util.List;

public class PredictionDtos {

    public record CreatePredictionRequest(
            @Min(value = 1, message = "inningsNumber must be 1 or 2")
            @Max(value = 2, message = "inningsNumber must be 1 or 2")
            int inningsNumber,

            @Min(value = 1, message = "overNumber must be between 1 and 20")
            @Max(value = 20, message = "overNumber must be between 1 and 20")
            int overNumber,

            @NotBlank(message = "bucket is required")
            @Pattern(regexp = "^[ABC]$", message = "bucket must be A, B, or C")
            String bucket
    ) {}

    public record PredictionDto(
            Long id,
            Long matchId,
            Long inningsId,
            int overNumber,
            String predictedBucket,
            Integer actualRuns,
            String actualBucket,
            int pointsAwarded,
            String status,
            Instant createdAt,
            Instant settledAt
    ) {}

    public record LeaderboardEntryDto(
            int rank,
            Long userId,
            String username,
            int totalPoints
    ) {}

    public record LeaderboardResponse(
            List<LeaderboardEntryDto> topEntries,
            Integer currentUserRank,
            Integer currentUserPoints
    ) {}
}
