package com.krikbuzz.live.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "innings_summaries")
public class InningsSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "match_id", nullable = false)
    private Long matchId;

    @Column(name = "innings_id", nullable = false, unique = true)
    private Long inningsId;

    @Column(name = "summary_text", nullable = false, columnDefinition = "TEXT")
    private String summaryText;

    @Column(name = "highlights_json", nullable = false, columnDefinition = "TEXT")
    private String highlightsJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public InningsSummary() {}

    public InningsSummary(Long matchId, Long inningsId, String summaryText, String highlightsJson) {
        this.matchId = matchId;
        this.inningsId = inningsId;
        this.summaryText = summaryText;
        this.highlightsJson = highlightsJson;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getMatchId() { return matchId; }
    public Long getInningsId() { return inningsId; }
    public String getSummaryText() { return summaryText; }
    public String getHighlightsJson() { return highlightsJson; }
    public Instant getCreatedAt() { return createdAt; }
}
