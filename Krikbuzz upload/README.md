# Krikbuzz Live

A real-time, AI-powered cricket match centre, prediction leaderboard, and moderated fan chat built with **React + Vite + Tailwind CSS**, **Java 21 + Spring Boot 3**, **MySQL (TiDB Cloud compatible)**, **Flyway**, **STOMP WebSockets**, and the **Google Gemini API**.

## Architecture
See [docs/architecture.md](docs/architecture.md) for the Mermaid architecture diagram, project walkthrough, and likely interview questions.

## Demo Login Credentials (Default Dev Seed)
| Role | Email | Password |
| :--- | :--- | :--- |
| USER | `user@krikbuzz.live` | `UserPass123!` |
| ADMIN | `admin@krikbuzz.live` | `AdminPass123!` |

*(Override these via `DEMO_USER_*` and `DEMO_ADMIN_*` environment variables in production.)*

## Local Setup

### 1. Database
Create a MySQL 8 database:
```sql
CREATE DATABASE krikbuzz_live;
```

### 2. Backend (`backend/`)
Copy `.env.example` values into your environment, then run:
```bash
cd backend
mvn spring-boot:run
```
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health check: `http://localhost:8080/actuator/health`

### 3. Frontend (`frontend/`)
```bash
cd frontend
npm install
npm run dev
```
- App URL: `http://localhost:5173`

## Running Tests

### Backend Unit & AI Tests
```bash
cd backend
mvn test
```

### k6 Load Test (50 Concurrent WebSocket Users)
Start the backend and simulator first, then run:
```bash
k6 run k6/ws-load-test.js
```

## Deployment & Free-Tier Limits
- **Frontend (Netlify)**: Deploy `frontend/` with build command `npm run build` and publish directory `dist`. `netlify.toml` handles SPA routing redirects.
- **Backend (Render / Railway)**: Deploy `backend/` using `backend/Dockerfile`. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `GEMINI_API_KEY`, `GEMINI_MODEL`, and `CORS_ALLOWED_ORIGINS`.
- **Database (TiDB Cloud Serverless)**: Fully MySQL-compatible. Ensure `useSSL=true` in `DB_URL`.
- **Free-Tier Impact on Live Demo**:
  - **Render Free Tier** spins down after ~15 minutes of inactivity. The first request after sleep takes **30–60 seconds** to cold-start and also pauses the in-memory `@Scheduled` simulator tick until the container wakes up (it automatically resumes from `simulator_state` in the DB once awake).
  - **Gemini API Free Tier** enforces strict requests-per-minute limits; Krikbuzz Live mitigates this by calling AI commentary only on key events (`FOUR`, `SIX`, `WICKET`) via a bounded async queue and falling back to template commentary / local moderation filter when rate-limited.

## One-link deployment (no database setup)
The root `Dockerfile` builds the frontend and backend into one service that uses an in-memory H2 database.
On Render: New > Web Service > pick this repo and branch > Runtime: Docker > Instance type: Free.
Scores, accounts and predictions reset whenever the service restarts.
