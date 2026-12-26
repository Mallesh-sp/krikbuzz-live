package com.krikbuzz.live.controller;

import com.krikbuzz.live.service.InningsSummaryService;
import com.krikbuzz.live.service.InningsSummaryService.InningsSummaryDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/matches/demo")
@Tag(name = "Innings Summaries", description = "AI-generated innings summaries with 3 factual highlights")
public class InningsSummaryController {

    private final InningsSummaryService summaryService;

    public InningsSummaryController(InningsSummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping("/summaries")
    @Operation(summary = "Get completed innings summaries for the active demo match")
    public ResponseEntity<List<InningsSummaryDto>> getSummaries() {
        return ResponseEntity.ok(summaryService.getActiveMatchSummaries());
    }
}
