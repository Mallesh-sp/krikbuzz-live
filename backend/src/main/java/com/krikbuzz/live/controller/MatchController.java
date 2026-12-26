package com.krikbuzz.live.controller;

import com.krikbuzz.live.dto.MatchDtos.BallDto;
import com.krikbuzz.live.dto.MatchDtos.LiveMatchDto;
import com.krikbuzz.live.dto.MatchDtos.ScorecardDto;
import com.krikbuzz.live.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@Tag(name = "Matches", description = "Live scoreboard, scorecard, and ball-by-ball recovery feed")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @GetMapping("/demo")
    @Operation(summary = "Get active demo match summary and scoreboard")
    public ResponseEntity<LiveMatchDto> getDemoMatch() {
        return ResponseEntity.ok(matchService.getLiveMatch());
    }

    @GetMapping("/demo/scorecard")
    @Operation(summary = "Get full batting and bowling scorecard for active demo match")
    public ResponseEntity<ScorecardDto> getScorecard() {
        return ResponseEntity.ok(matchService.getScorecard());
    }

    @GetMapping("/demo/balls")
    @Operation(summary = "Get deliveries after a given sequence number for gap recovery")
    public ResponseEntity<List<BallDto>> getBallsAfter(
            @RequestParam(defaultValue = "0") long after,
            @RequestParam(defaultValue = "100") int limit
    ) {
        return ResponseEntity.ok(matchService.getBallsAfter(after, limit));
    }
}
