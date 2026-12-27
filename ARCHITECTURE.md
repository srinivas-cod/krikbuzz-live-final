# Krikbuzz Live — Architecture

## System Diagram

```mermaid
flowchart LR
    U[Browser / Mobile Client] -->|HTTPS REST| V[Vercel: React + Vite Frontend]
    V -->|REST /api/* + JWT Bearer| R[Render: Spring Boot 4.2.1 API]
    U -->|WSS /ws?matchId=...&since=...| R
    R -->|Spring Data JPA + HikariCP| DB[(Supabase PostgreSQL 17)]
```

## Components

- **Frontend (`frontend/`)**: React 19 + Vite SPA deployed on Vercel. Connects via `VITE_API_URL` (REST) and `VITE_WS_URL` (WebSocket). Supports reconnect replay with `since=<lastSeq>`.
- **Backend (`backend/`)**: Java 21 + Spring Boot 4.2.1 + Spring Security (stateless JWT with JJWT 0.12.6, BCrypt, `FAN`/`ADMIN` RBAC) + Spring WebSocket + Spring Data JPA. Deployed as a Docker container on Render.
- **Database (Supabase PostgreSQL 17)**: Connected via Session Pooler using `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` environment variables.

## Data Model (PostgreSQL)

1. **`users`**: `id` (PK), `username`, `email` (UNIQUE), `password_hash`, `role` (`FAN`/`ADMIN`), `created_at`
2. **`matches`**: `id` (PK), `title`, `team_a`, `team_b`, `venue`, `total_overs`, `status`, `current_innings`, innings 1/2 runs/wickets/legal_balls, `striker`, `non_striker`, `current_bowler`, `last_sequence`, `result_summary`, timestamps
3. **`deliveries`**: `id` (PK), `match_id` (FK), `sequence` (`UNIQUE (match_id, sequence)`), `innings`, `over_number`, `ball_in_over`, `over_ball_label`, `batsman`, `bowler`, `runs_off_bat`, `extra_type`, `extra_runs`, `total_runs`, `legal_delivery`, `wicket`, `wicket_type`, `dismissed_player`, `commentary`, `commentary_source`, `timestamp`
4. **`predictions`**: `id` (PK), `match_id` (FK), `innings`, `over_number`, `user_id` (FK), `username`, `bucket` (`0-5`/`6-10`/`11+`), `actual_runs`, `actual_bucket`, `settled`, `points_awarded`, `created_at` (`UNIQUE (match_id, innings, over_number, user_id)`)
5. **`chat_messages`**: `id` (PK), `match_id` (FK), `user_id`, `username`, `role`, `text`, `moderation_status` (`APPROVED`/`FLAGGED`/`BLOCKED`), `moderation_reason`, `timestamp`

## Key Design Decisions & Trade-offs

- **PostgreSQL (Supabase) over in-memory/MongoDB**: Ensures match history, users, predictions, and chat survive backend restarts with strong relational uniqueness constraints for delivery sequence numbers and per-over predictions.
- **Synchronized delivery allocation**: `MatchService.recordDelivery` runs `synchronized` and writes monotonic `sequence` numbers enforced by `UNIQUE (match_id, sequence)`.
- **Raw Spring WebSocket over STOMP**: Lightweight, low-overhead fan-out at `/ws?matchId=<id>&since=<seq>` with immediate missed-delivery replay before live frames.
- **Deterministic AI fallbacks**: Commentary (`DETERMINISTIC_FALLBACK`), Ask the Match (`GROUNDED_DETERMINISTIC_ENGINE`), and Chat Moderation (`APPROVED`/`FLAGGED`/`BLOCKED`, HTTP `422` on blocked) work reliably with zero external paid API key dependencies and never hallucinate facts.
- **Stateless JWT Auth**: Uses `Authorization: Bearer <token>` with `allowCredentials(false)` and explicit CORS origins configured via `KRIKBUZZ_CORS_ORIGINS`.
