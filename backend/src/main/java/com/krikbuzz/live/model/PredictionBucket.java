package com.krikbuzz.live.model;

public enum PredictionBucket {
    A, // 0-5 runs
    B, // 6-10 runs
    C; // 11+ runs

    public static PredictionBucket fromRuns(int runs) {
        if (runs <= 5) return A;
        if (runs <= 10) return B;
        return C;
    }
}
