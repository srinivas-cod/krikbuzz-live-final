# Krikbuzz Live — AI-Powered Real-Time Cricket Match Centre

Full-stack real-time cricket match centre built with **Java 21**, **Spring Boot 4.2.1**, **Spring Security + JJWT 0.12.6**, **Spring WebSocket**, **Spring Data JPA + Supabase PostgreSQL 17**, **React**, and **Vite**.

## Live Links

- **Backend API**: https://krikbuzz-live-final.onrender.com
- **Health Check**: https://krikbuzz-live-final.onrender.com/api/health
- **GitHub Repository**: https://github.com/srinivas-cod/krikbuzz-live-final

## Seeded Demo Accounts

- **Admin**: `admin@krikbuzz.live` / `admin123` (`ROLE_ADMIN`)
- **Fan**: `fan@krikbuzz.live` / `fan123` (`ROLE_FAN`)

## Features

1. **JWT Signup/Login & Role-Based Authorization** (`FAN` / `ADMIN`) with BCrypt password hashing (`POST /api/auth/signup`, `POST /api/auth/login` returning `{token, user}`).
2. **Match Management & Ball-by-Ball Scoring** with monotonic sequence numbers, extras (`WIDE`, `NO_BALL`, `BYE`, `LEG_BYE`), wickets, strike rotation, innings break, target calculation, and match result.
3. **Real-Time WebSocket Broadcasting** at `/ws?matchId=<id>&since=<seq>` sending `{"type":"ball","seq":integer,...}` with missed-delivery replay on reconnect.
4. **Over Prediction Game** (`{innings, over, bucket}` for `0-5`, `6-10`, `11+`) with over-start locking, duplicate prevention, 10 exact / 3 adjacent scoring, and live leaderboard.
5. **Real-Time Match Chat** with server-side rate limiting (5 messages / 10s) and AI moderation returning HTTP `422` for abusive/blocked messages.
6. **Ball-by-Ball Commentary** (`DETERMINISTIC_FALLBACK`) and **Ask the Match** (`GROUNDED_DETERMINISTIC_ENGINE`) with refusals for unsupported questions.
7. **Responsive React Dashboard** with loading, empty, and error states, plus full **ADMIN Scoring Controls**.
8. **PostgreSQL Persistence (Supabase)** across all 5 tables: `users`, `matches`, `deliveries`, `predictions`, `chat_messages`.

## Key API Endpoints

- `GET /api/health` → `{"status":"ok"}`
- `POST /api/auth/signup` `{email, password, name}` → `{token, user}`
- `POST /api/auth/login` `{email, password}` → `{token, user}`
- `GET /api/matches`
- `GET /api/matches/{id}/balls?since=<seq>` → `{"balls":[...]}`
- `WS /ws?matchId=<id>&since=<seq>`
- `POST /api/matches/{id}/predictions` `{innings, over, bucket}`
- `GET /api/matches/{id}/leaderboard`
- `POST /api/matches/{id}/chat` `{text}` (HTTP `422` for blocked/abusive messages)
- `POST /api/matches/{id}/ask` `{question}` → `{answer}`
- `POST /api/matches/{id}/simulate` (`ROLE_ADMIN` only)

## Local Setup

### Backend
```powershell
cd backend
# Set DATABASE_URL, DATABASE_USERNAME, DATABASE_PASSWORD (see backend/.env.example)
mvn test
mvn spring-boot:run
```

### Frontend
```powershell
cd frontend
npm install
npm run dev
```

## Environment Variables

- **Backend**: `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `KRIKBUZZ_JWT_SECRET`, `KRIKBUZZ_CORS_ORIGINS`, `PORT`
- **Frontend**: `VITE_API_URL`, `VITE_WS_URL`

## AI Usage Log

- **Commentary**: Uses an honest deterministic generator (`DETERMINISTIC_FALLBACK`) grounded strictly in each delivery's runs, extras, and wicket state.
- **Ask the Match**: Uses a grounded deterministic stats engine (`GROUNDED_DETERMINISTIC_ENGINE`) that computes answers from stored match/delivery data and explicitly refuses unsupported questions (weather, career stats, future win predictions, rankings, pitch).
- **Chat Moderation**: Deterministic rule engine classifying messages as `APPROVED`, `FLAGGED`, or `BLOCKED` (returns HTTP `422` for blocked/abusive messages).
- **Development Assistance**: Built with AI coding assistance for scaffolding, Spring Boot 4.2.1 Jackson 3 compatibility, Supabase JPA migration, Docker/Vercel deployment config, and test creation.
