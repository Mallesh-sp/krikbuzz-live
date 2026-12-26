package com.krikbuzz.live.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.live.dto.AskDtos.AskResponse;
import com.krikbuzz.live.dto.MatchDtos.BatterSummaryDto;
import com.krikbuzz.live.dto.MatchDtos.InningsScorecardDto;
import com.krikbuzz.live.dto.MatchDtos.ScorecardDto;
import com.krikbuzz.live.model.Ball;
import com.krikbuzz.live.model.BallOutcome;
import com.krikbuzz.live.model.MatchEntity;
import com.krikbuzz.live.model.MatchStatus;
import com.krikbuzz.live.model.Role;
import com.krikbuzz.live.model.User;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.repository.UserRepository;
import com.krikbuzz.live.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AskMatchServiceAiTest {

    @Mock private MatchService matchService;
    @Mock private ScorecardService scorecardService;
    @Mock private BallRepository ballRepository;
    @Mock private UserRepository userRepository;
    @Mock private GeminiService geminiService;

    private AskMatchService askMatchService;

    @BeforeEach
    void setUp() {
        askMatchService = new AskMatchService(
                matchService,
                scorecardService,
                ballRepository,
                userRepository,
                new SlidingWindowRateLimiter(),
                geminiService,
                new ObjectMapper()
        );

        User user = new User("fan", "fan@krikbuzz.live", "hash", Role.USER);
        when(userRepository.findByEmailIgnoreCase("fan@krikbuzz.live")).thenReturn(Optional.of(user));

        MatchEntity match = new MatchEntity("demo", "India", "Australia", MatchStatus.LIVE);
        when(matchService.getActiveDemoMatch()).thenReturn(match);

        ScorecardDto scorecard = new ScorecardDto(
                "demo", 1L, "India", "Australia", "LIVE", null,
                List.of(new InningsScorecardDto(
                        1, "India", "Australia", 120, 2, "12.0", 2, 1,
                        List.of(new BatterSummaryDto(10L, "V. Kohli", 58, 34, 6, 2, 170.6, true, false)),
                        List.of()
                ))
        );
        when(scorecardService.buildScorecard(match)).thenReturn(scorecard);
        when(ballRepository.findByMatchIdOrderBySequenceNumberAsc(match.getId())).thenReturn(List.of(
                new Ball(1L, 1L, 1L, 1, 1, 10L, 11L, 20L, BallOutcome.SIX, null, "SIX!"),
                new Ball(2L, 1L, 1L, 1, 2, 10L, 11L, 20L, BallOutcome.SIX, null, "SIX!")
        ));
    }

    @Test
    void returnsGroundedStatsFromDatabase() {
        when(geminiService.generateText(anyString(), anyString()))
                .thenReturn(Optional.of("V. Kohli is top scorer with 58 runs off 34 balls."));

        AskResponse response = askMatchService.askMatch("fan@krikbuzz.live", "Who is top scorer?");
        assertTrue(response.grounded());
        assertEquals(58, response.factsUsed().get("topScorerRuns"));
        assertEquals(2L, response.factsUsed().get("totalSixes"));
        assertTrue(response.answer().contains("58"));
    }

    @Test
    void refusesUnanswerableQuestions() {
        when(geminiService.generateText(anyString(), anyString()))
                .thenReturn(Optional.of(AskMatchService.INSUFFICIENT_DATA_REPLY));

        AskResponse response = askMatchService.askMatch("fan@krikbuzz.live", "What is the weather tomorrow?");
        assertFalse(response.grounded());
        assertEquals(AskMatchService.INSUFFICIENT_DATA_REPLY, response.answer());
    }
}
