package com.krikbuzz.live.controller;

import com.krikbuzz.live.dto.PredictionDtos.CreatePredictionRequest;
import com.krikbuzz.live.dto.PredictionDtos.LeaderboardResponse;
import com.krikbuzz.live.dto.PredictionDtos.PredictionDto;
import com.krikbuzz.live.service.PredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Predictions & Leaderboard", description = "Over run bucket predictions and live leaderboard")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping("/matches/demo/predictions")
    @Operation(summary = "Submit a prediction for an upcoming over (A=0-5, B=6-10, C=11+)")
    public ResponseEntity<PredictionDto> createPrediction(
            @Valid @RequestBody CreatePredictionRequest request,
            Authentication authentication
    ) {
        PredictionDto created = predictionService.placePrediction(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/predictions/me")
    @Operation(summary = "Get current user's prediction history")
    public ResponseEntity<List<PredictionDto>> getMyPredictions(Authentication authentication) {
        return ResponseEntity.ok(predictionService.getMyPredictions(authentication.getName()));
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Get top users ordered by total prediction points")
    public ResponseEntity<LeaderboardResponse> getLeaderboard(Authentication authentication) {
        String email = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(predictionService.getLeaderboard(email));
    }
}
