package com.krikbuzz.live.controller;

import com.krikbuzz.live.dto.AskDtos.AskRequest;
import com.krikbuzz.live.dto.AskDtos.AskResponse;
import com.krikbuzz.live.service.AskMatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches/demo")
@Tag(name = "Ask the Match", description = "Fact-grounded AI Q&A powered by database stats and Gemini")
public class AskController {

    private final AskMatchService askMatchService;

    public AskController(AskMatchService askMatchService) {
        this.askMatchService = askMatchService;
    }

    @PostMapping("/ask")
    @Operation(summary = "Ask a question about the current match (rate limited)")
    public ResponseEntity<AskResponse> ask(
            @Valid @RequestBody AskRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(askMatchService.askMatch(authentication.getName(), request.question()));
    }
}
