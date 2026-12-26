package com.krikbuzz.live.model;

public enum BallOutcome {
    DOT(0, 0, true, false),
    ONE(1, 0, true, false),
    TWO(2, 0, true, false),
    THREE(3, 0, true, false),
    FOUR(4, 0, true, false),
    SIX(6, 0, true, false),
    WICKET(0, 0, true, true),
    WIDE(0, 1, false, false),
    NO_BALL(0, 1, false, false);

    private final int runsOffBat;
    private final int extraRuns;
    private final boolean legalDelivery;
    private final boolean wicket;

    BallOutcome(int runsOffBat, int extraRuns, boolean legalDelivery, boolean wicket) {
        this.runsOffBat = runsOffBat;
        this.extraRuns = extraRuns;
        this.legalDelivery = legalDelivery;
        this.wicket = wicket;
    }

    public int getRunsOffBat() { return runsOffBat; }
    public int getExtraRuns() { return extraRuns; }
    public int getTotalRuns() { return runsOffBat + extraRuns; }
    public boolean isLegalDelivery() { return legalDelivery; }
    public boolean isWicket() { return wicket; }
}
