package com.krikbuzz.live.service;

import com.krikbuzz.live.model.BallOutcome;
import org.springframework.stereotype.Component;

@Component
public class CommentaryTemplateService {

    public String buildTemplate(int overNumber, int ballInOver, String bowlerName, String batterName, BallOutcome outcome) {
        String overLabel = (overNumber - 1) + "." + ballInOver;
        return switch (outcome) {
            case DOT -> overLabel + " " + bowlerName + " to " + batterName + ", no run.";
            case ONE -> overLabel + " " + bowlerName + " to " + batterName + ", 1 run.";
            case TWO -> overLabel + " " + bowlerName + " to " + batterName + ", 2 runs.";
            case THREE -> overLabel + " " + bowlerName + " to " + batterName + ", 3 runs.";
            case FOUR -> overLabel + " " + bowlerName + " to " + batterName + ", FOUR! 4 runs added.";
            case SIX -> overLabel + " " + bowlerName + " to " + batterName + ", SIX! 6 runs added.";
            case WICKET -> overLabel + " " + bowlerName + " to " + batterName + ", OUT! Wicket falls.";
            case WIDE -> overLabel + " " + bowlerName + " to " + batterName + ", wide ball. 1 extra run.";
            case NO_BALL -> overLabel + " " + bowlerName + " to " + batterName + ", no-ball! 1 extra run.";
        };
    }
}
