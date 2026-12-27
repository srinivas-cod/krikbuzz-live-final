# Krikbuzz Live — AI-Powered Real-Time Cricket Match Centre

Built with **Java 21**, **Spring Boot 4.2.1**, **JJWT 0.12.6**, **Spring Security**, **Spring WebSocket**, **React**, and **Vite**.

## Features Implemented

1. **JWT Signup/Login & Role-Based Authorization** (`FAN` / `ADMIN`) with BCrypt password hashing.
2. **Match Management & Ball-by-Ball Scoring** (runs, wides, no-balls, byes, leg-byes, wickets, strike rotation, innings break, target calculation, match result).
3. **Real-Time WebSocket Broadcasting** at `/ws/match?matchId=<id>&afterSeq=<seq>`.
4. **Sequence Numbers & Missed-Delivery Replay** on reconnect (`afterSeq` query parameter + REST `/api/matches/{id}/deliveries?afterSeq=`).
5. **Over Prediction Game** with automatic locking once an over starts, settlement at over completion, and live leaderboard broadcast.
6. **Real-Time Match Chat** with per-user rate limiting (5 messages / 10 seconds) and deterministic AI moderation (`APPROVED`, `FLAGGED`, `BLOCKED`).
7. **Ball-by-Ball Commentary** with an honest `DETERMINISTIC_FALLBACK` source tag.
8. **Ask the Match** with answers strictly grounded in stored match statistics (`GROUNDED_DETERMINISTIC_ENGINE`).
9. **Responsive React Dashboard** with live WebSocket status, loading/empty/error states, and full **ADMIN Scoring Controls**.

## Seeded Accounts

- **Admin**: `admin@krikbuzz.live` / `admin123` (`ROLE_ADMIN`)
- **Fan**: `fan@krikbuzz.live` / `fan123` (`ROLE_FAN`)

## Startup Instructions

### 1. Backend (Spring Boot)
```powershell
cd backend
mvn test
mvn spring-boot:run
```
Runs on `http://localhost:8080`. Health check: `http://localhost:8080/actuator/health`.

### 2. Frontend (React + Vite)
```powershell
cd frontend
npm install
npm run dev
```
Runs on `http://localhost:5173` (proxies `/api` and `/ws` to `http://localhost:8080`).

## Architecture (MongoDB-Ready)

All persistence goes through repository interfaces in `com.krikbuzz.live.repository`:
- `UserRepository`
- `MatchRepository`
- `DeliveryRepository`
- `PredictionRepository`
- `ChatRepository`

Current implementations live in `com.krikbuzz.live.repository.impl` (`InMemory*Repository`). To integrate MongoDB Atlas later, implement those 5 interfaces with Spring Data MongoDB without modifying the service or controller layers.

## Known Limitations

- Data is stored in-memory and resets when the backend restarts.
- AI Commentary, Ask the Match, and Chat Moderation use honest deterministic engines/fallbacks rather than calling a paid external LLM API (no API key required locally).
- Admin accounts are seeded via `DataSeeder` rather than exposed via public signup.
