package com.krikbuzz.live.service;

import com.krikbuzz.live.model.PredictionBucket;
import org.springframework.stereotype.Service;

@Service
public class PredictionScoringService {

    /**
     * Exact match = 10, adjacent (A-B or B-C) = 3, opposite (A-C) = 0.
     */
    public int calculatePoints(PredictionBucket predicted, PredictionBucket actual) {
        if (predicted == actual) {
            return 10;
        }
        int diff = Math.abs(predicted.ordinal() - actual.ordinal());
        return diff == 1 ? 3 : 0;
    }

    public PredictionBucket bucketForRuns(int totalRunsInOver) {
        return PredictionBucket.fromRuns(totalRunsInOver);
    }
}
