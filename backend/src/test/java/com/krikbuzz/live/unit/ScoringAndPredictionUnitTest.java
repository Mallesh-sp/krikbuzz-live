package com.krikbuzz.live.unit;

import com.krikbuzz.live.model.BallOutcome;
import com.krikbuzz.live.model.Innings;
import com.krikbuzz.live.model.PredictionBucket;
import com.krikbuzz.live.service.PredictionScoringService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoringAndPredictionUnitTest {

    private final PredictionScoringService scoringService = new PredictionScoringService();

    @Test
    void widesAndNoBallsAddRunsWithoutCountingAsLegalDeliveries() {
        Innings innings = new Innings(1L, 1, "India", "Australia");

        // 2 legal balls, 1 wide, 1 no-ball, 1 four
        innings.setLegalBalls(2);
        innings.setTotalRuns(2);

        BallOutcome wide = BallOutcome.WIDE;
        assertFalse(wide.isLegalDelivery());
        assertEquals(1, wide.getTotalRuns());
        innings.setTotalRuns(innings.getTotalRuns() + wide.getTotalRuns());

        BallOutcome noBall = BallOutcome.NO_BALL;
        assertFalse(noBall.isLegalDelivery());
        assertEquals(1, noBall.getTotalRuns());
        innings.setTotalRuns(innings.getTotalRuns() + noBall.getTotalRuns());

        BallOutcome four = BallOutcome.FOUR;
        assertTrue(four.isLegalDelivery());
        innings.setLegalBalls(innings.getLegalBalls() + 1);
        innings.setTotalRuns(innings.getTotalRuns() + four.getTotalRuns());

        assertEquals(3, innings.getLegalBalls());
        assertEquals("0.3", innings.formatOvers());
        assertEquals(8, innings.getTotalRuns());
    }

    @Test
    void predictionBucketBoundariesAreCorrect() {
        assertEquals(PredictionBucket.A, scoringService.bucketForRuns(0));
        assertEquals(PredictionBucket.A, scoringService.bucketForRuns(5));
        assertEquals(PredictionBucket.B, scoringService.bucketForRuns(6));
        assertEquals(PredictionBucket.B, scoringService.bucketForRuns(10));
        assertEquals(PredictionBucket.C, scoringService.bucketForRuns(11));
        assertEquals(PredictionBucket.C, scoringService.bucketForRuns(24));
    }

    @Test
    void predictionPointsAwardExactAdjacentAndOppositeCorrectly() {
        assertEquals(10, scoringService.calculatePoints(PredictionBucket.A, PredictionBucket.A));
        assertEquals(10, scoringService.calculatePoints(PredictionBucket.B, PredictionBucket.B));
        assertEquals(10, scoringService.calculatePoints(PredictionBucket.C, PredictionBucket.C));

        assertEquals(3, scoringService.calculatePoints(PredictionBucket.A, PredictionBucket.B));
        assertEquals(3, scoringService.calculatePoints(PredictionBucket.B, PredictionBucket.A));
        assertEquals(3, scoringService.calculatePoints(PredictionBucket.B, PredictionBucket.C));
        assertEquals(3, scoringService.calculatePoints(PredictionBucket.C, PredictionBucket.B));

        assertEquals(0, scoringService.calculatePoints(PredictionBucket.A, PredictionBucket.C));
        assertEquals(0, scoringService.calculatePoints(PredictionBucket.C, PredictionBucket.A));
    }
}
