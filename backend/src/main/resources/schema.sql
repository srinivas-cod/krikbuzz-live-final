-- Krikbuzz Live PostgreSQL Schema (Supabase)
-- Safe to run multiple times (IF NOT EXISTS)

CREATE TABLE IF NOT EXISTS users (
    id              VARCHAR(64) PRIMARY KEY,
    username        VARCHAR(64) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    role            VARCHAR(16) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS matches (
    id                  VARCHAR(64) PRIMARY KEY,
    title               VARCHAR(255) NOT NULL,
    team_a              VARCHAR(64) NOT NULL,
    team_b              VARCHAR(64) NOT NULL,
    venue               VARCHAR(255) NOT NULL,
    total_overs         INTEGER NOT NULL,
    status              VARCHAR(32) NOT NULL,
    current_innings     INTEGER NOT NULL,
    batting_team        VARCHAR(64) NOT NULL,
    bowling_team        VARCHAR(64) NOT NULL,
    innings1_runs       INTEGER NOT NULL DEFAULT 0,
    innings1_wickets    INTEGER NOT NULL DEFAULT 0,
    innings1_legal_balls INTEGER NOT NULL DEFAULT 0,
    innings2_runs       INTEGER NOT NULL DEFAULT 0,
    innings2_wickets    INTEGER NOT NULL DEFAULT 0,
    innings2_legal_balls INTEGER NOT NULL DEFAULT 0,
    striker             VARCHAR(128) NOT NULL,
    non_striker         VARCHAR(128) NOT NULL,
    current_bowler      VARCHAR(128) NOT NULL,
    last_sequence       BIGINT NOT NULL DEFAULT 0,
    result_summary      VARCHAR(255),
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS deliveries (
    id                  VARCHAR(64) PRIMARY KEY,
    match_id            VARCHAR(64) NOT NULL REFERENCES matches(id) ON DELETE CASCADE,
    sequence            BIGINT NOT NULL,
    innings             INTEGER NOT NULL,
    over_number         INTEGER NOT NULL,
    ball_in_over        INTEGER NOT NULL,
    over_ball_label     VARCHAR(32) NOT NULL,
    batsman             VARCHAR(128) NOT NULL,
    bowler              VARCHAR(128) NOT NULL,
    runs_off_bat        INTEGER NOT NULL,
    extra_type          VARCHAR(16) NOT NULL,
    extra_runs          INTEGER NOT NULL,
    total_runs          INTEGER NOT NULL,
    legal_delivery      BOOLEAN NOT NULL,
    wicket              BOOLEAN NOT NULL,
    wicket_type         VARCHAR(32),
    dismissed_player    VARCHAR(128),
    commentary          TEXT,
    commentary_source   VARCHAR(64),
    timestamp           TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_delivery_match_seq UNIQUE (match_id, sequence)
);

CREATE TABLE IF NOT EXISTS predictions (
    id              VARCHAR(64) PRIMARY KEY,
    match_id        VARCHAR(64) NOT NULL REFERENCES matches(id) ON DELETE CASCADE,
    innings         INTEGER NOT NULL,
    over_number     INTEGER NOT NULL,
    user_id         VARCHAR(64) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    username        VARCHAR(64) NOT NULL,
    bucket          VARCHAR(16) NOT NULL,
    actual_runs     INTEGER,
    actual_bucket   VARCHAR(16),
    settled         BOOLEAN NOT NULL DEFAULT FALSE,
    points_awarded  INTEGER NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_prediction_user_over UNIQUE (match_id, innings, over_number, user_id)
);

CREATE TABLE IF NOT EXISTS chat_messages (
    id                  VARCHAR(64) PRIMARY KEY,
    match_id            VARCHAR(64) NOT NULL REFERENCES matches(id) ON DELETE CASCADE,
    user_id             VARCHAR(64) NOT NULL,
    username            VARCHAR(64) NOT NULL,
    role                VARCHAR(16) NOT NULL,
    text                TEXT NOT NULL,
    moderation_status   VARCHAR(16) NOT NULL,
    moderation_reason   VARCHAR(255),
    timestamp           TIMESTAMPTZ NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_deliveries_match_seq ON deliveries(match_id, sequence);
CREATE INDEX IF NOT EXISTS idx_predictions_match_inn_over ON predictions(match_id, innings, over_number);
CREATE INDEX IF NOT EXISTS idx_chat_match_ts ON chat_messages(match_id, timestamp);
