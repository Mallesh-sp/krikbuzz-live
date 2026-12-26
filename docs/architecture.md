# Krikbuzz Live — Architecture & Interview Guide

## Architecture Diagram

```mermaid
flowchart LR
    Client["React + Vite Client<br/>(Netlify)"] -->|REST + JWT| API["Spring Boot API<br/>(Render / Railway)"]
    Client <-->|STOMP / WebSocket| WS["STOMP Broker<br/>(/topic/match/demo*)"]
    API --> Security["JwtAuthFilter &<br/>WebSocketAuthInterceptor"]
    API --> Sim["SimulatorService<br/>(@Scheduled + DB Lease)"]
    Sim --> DB[("MySQL 8 / TiDB Cloud<br/>(Flyway Migrations)")]
    API --> DB
    Sim -.->|AFTER_COMMIT Event| Broadcaster["MatchEventBroadcaster"]
    Broadcaster --> WS
    Broadcaster -.->|AFTER_COMMIT| Pred["PredictionService<br/>(Exact-Once Settlement)"]
    Broadcaster -.->|Async Bounded Queue| AI["AiCommentaryService"]
    API --> Ask["AskMatchService<br/>(DB Stats Only)"]
    API --> Mod["ModerationService<br/>(Local -> Gemini)"]
    AI --> Gemini["Google Gemini API"]
    Ask --> Gemini
    Mod --> Gemini
```

## Project Walkthrough (Interview Pitch)
1. **Single-Simulator Guarantee**: `simulator_state` row `id = 1` holds a distributed lease (`lock_owner`, `lock_expires_at`) acquired with `SELECT ... FOR UPDATE`. Even with multiple instances or restarts, only one simulator runs and resumes from persisted state.
2. **DB-First Delivery & Reconnection**: Every delivery gets a strictly increasing `sequence_number` inside the DB transaction. WebSocket broadcast runs *after commit* (`AFTER_COMMIT`). If a client reconnects or detects a gap (`seq > lastSeq + 1`), it calls `GET /api/matches/demo/balls?after={lastSeq}`, merges, and deduplicates.
3. **Server-Side Prediction Integrity**: Over locks are enforced strictly on server match/simulator state (never client clock). One prediction per user per over is guaranteed by `UNIQUE (user_id, innings_id, over_number)`. Incomplete overs are voided on innings end.
4. **REST-First Chat & Moderation**: Chat messages go through `POST /api/matches/demo/chat` so HTTP `429` (5 msgs / 10s) and `422` (local filter → Gemini moderation) are deterministic and testable. Rejected messages are never stored or broadcast.
5. **Fact-Grounded AI**: `AskMatchService` computes every statistic in Java/SQL and wraps user questions in prompt-injection delimiters. `AiCommentaryService` runs asynchronously on a bounded queue for `FOUR`, `SIX`, and `WICKET` only.

## Likely Interview Questions
- **Q: Why use REST `POST` for chat instead of sending directly over WebSocket?**
  A: REST gives clean, testable HTTP status codes (`201`, `422`, `429`), built-in validation, and easy rate limiting before the message is broadcast to all subscribers.
- **Q: How do you prevent duplicate WebSocket deliveries on reconnect?**
  A: Every ball has a globally monotonic `sequence_number`. The client tracks `lastSeqRef`, fetches `after={lastSeqRef}` on reconnect or gap, merges into a `Map` keyed by `sequenceNumber`, and sorts.
- **Q: How do you prevent Gemini from hallucinating match stats?**
  A: Gemini never computes numbers. The backend queries MySQL, builds a `MATCH_FACTS` JSON object, and instructs Gemini to answer solely from those facts or return `"I don't have enough match data to answer that."`
