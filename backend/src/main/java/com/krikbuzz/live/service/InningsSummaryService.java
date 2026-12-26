package com.krikbuzz.live.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.live.dto.MatchDtos.BatterSummaryDto;
import com.krikbuzz.live.dto.MatchDtos.BowlerSummaryDto;
import com.krikbuzz.live.dto.MatchDtos.InningsScorecardDto;
import com.krikbuzz.live.dto.MatchDtos.ScorecardDto;
import com.krikbuzz.live.model.InningsSummary;
import com.krikbuzz.live.model.MatchEntity;
import com.krikbuzz.live.repository.InningsSummaryRepository;
import com.krikbuzz.live.repository.MatchRepository;
import com.krikbuzz.live.service.MatchEvents.InningsEndedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class InningsSummaryService {

    private static final Logger log = LoggerFactory.getLogger(InningsSummaryService.class);

    public record InningsSummaryDto(
            Long id,
            Long inningsId,
            String summaryText,
            List<String> highlights,
            Instant createdAt
    ) {}

    private static final String SUMMARY_SYSTEM_PROMPT =
            "You are a concise cricket analyst. Summarize the completed innings in 2 short factual sentences " +
            "using ONLY the provided highlights and score. Do not invent any extra numbers or details.";

    private final InningsSummaryRepository summaryRepository;
    private final MatchRepository matchRepository;
    private final MatchService matchService;
    private final ScorecardService scorecardService;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    public InningsSummaryService(
            InningsSummaryRepository summaryRepository,
            MatchRepository matchRepository,
            MatchService matchService,
            ScorecardService scorecardService,
            GeminiService geminiService,
            ObjectMapper objectMapper
    ) {
        this.summaryRepository = summaryRepository;
        this.matchRepository = matchRepository;
        this.matchService = matchService;
        this.scorecardService = scorecardService;
        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
    }

    @Async("aiCommentaryExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onInningsEnded(InningsEndedEvent event) {
        if (summaryRepository.findByInningsId(event.inningsId()).isPresent()) {
            return;
        }

        MatchEntity match = matchRepository.findById(event.matchId()).orElse(null);
        if (match == null) return;

        ScorecardDto scorecard = scorecardService.buildScorecard(match);
        InningsScorecardDto inn = scorecard.innings().stream()
                .filter(i -> i.inningsNumber() == event.inningsNumber())
                .findFirst()
                .orElse(null);
        if (inn == null) return;

        List<String> highlights = buildHighlights(inn);
        String defaultSummary = String.format(
                "%s finished on %d/%d in %s overs against %s.",
                inn.battingTeam(), inn.totalRuns(), inn.wickets(), inn.oversDisplay(), inn.bowlingTeam()
        );

        String prompt = defaultSummary + " Highlights: " + String.join(" | ", highlights);
        Optional<String> aiText = geminiService.generateText(SUMMARY_SYSTEM_PROMPT, prompt);
        String finalSummary = aiText.orElse(defaultSummary);

        String highlightsJson = "[]";
        try {
            highlightsJson = objectMapper.writeValueAsString(highlights);
        } catch (JsonProcessingException ignored) {}

        summaryRepository.save(new InningsSummary(match.getId(), event.inningsId(), finalSummary, highlightsJson));
        log.info("Generated innings summary for match={} innings={}", match.getId(), event.inningsNumber());
    }

    @Transactional(readOnly = true)
    public List<InningsSummaryDto> getActiveMatchSummaries() {
        MatchEntity match = matchService.getActiveDemoMatch();
        return summaryRepository.findByMatchIdOrderByIdAsc(match.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    private List<String> buildHighlights(InningsScorecardDto inn) {
        List<String> highlights = new ArrayList<>();

        BatterSummaryDto topBat = inn.batters().stream()
                .max(Comparator.comparingInt(BatterSummaryDto::runs))
                .orElse(null);
        if (topBat != null) {
            highlights.add(String.format("Top scorer: %s with %d (%d balls)", topBat.name(), topBat.runs(), topBat.balls()));
        }

        BowlerSummaryDto bestBowl = inn.bowlers().stream()
                .max(Comparator.comparingInt(BowlerSummaryDto::wickets)
                        .thenComparing(Comparator.comparingDouble(BowlerSummaryDto::economy).reversed()))
                .orElse(null);
        if (bestBowl != null) {
            highlights.add(String.format("Best bowler: %s (%d/%d in %s ov)", bestBowl.name(), bestBowl.wickets(), bestBowl.runs(), bestBowl.overs()));
        }

        int totalFours = inn.batters().stream().mapToInt(BatterSummaryDto::fours).sum();
        int totalSixes = inn.batters().stream().mapToInt(BatterSummaryDto::sixes).sum();
        highlights.add(String.format("Boundaries hit: %d fours and %d sixes", totalFours, totalSixes));

        return highlights;
    }

    private InningsSummaryDto toDto(InningsSummary entity) {
        List<String> highlights = List.of();
        try {
            highlights = objectMapper.readValue(entity.getHighlightsJson(), new TypeReference<>() {});
        } catch (JsonProcessingException ignored) {}
        return new InningsSummaryDto(entity.getId(), entity.getInningsId(), entity.getSummaryText(), highlights, entity.getCreatedAt());
    }
}
