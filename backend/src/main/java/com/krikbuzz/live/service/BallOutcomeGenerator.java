package com.krikbuzz.live.service;

import com.krikbuzz.live.model.BallOutcome;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class BallOutcomeGenerator {

    // Avoid optional random providers in reduced Java runtimes.
    private final Random random = new Random();

    /**
     * Generates realistic T20 delivery outcomes (sum = 100):
     * DOT: 32%, ONE: 30%, TWO: 9%, THREE: 1%, FOUR: 11%, SIX: 6%,
     * WICKET: 5%, WIDE: 4%, NO_BALL: 2%.
     */
    public BallOutcome nextOutcome() {
        int roll = random.nextInt(100);
        if (roll < 32) return BallOutcome.DOT;
        if (roll < 62) return BallOutcome.ONE;
        if (roll < 71) return BallOutcome.TWO;
        if (roll < 72) return BallOutcome.THREE;
        if (roll < 83) return BallOutcome.FOUR;
        if (roll < 89) return BallOutcome.SIX;
        if (roll < 94) return BallOutcome.WICKET;
        if (roll < 98) return BallOutcome.WIDE;
        return BallOutcome.NO_BALL;
    }
}
