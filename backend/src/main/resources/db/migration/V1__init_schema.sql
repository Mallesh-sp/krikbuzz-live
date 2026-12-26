-- =============================================================
-- Krikbuzz Live - Initial Schema (MySQL 8 / TiDB Cloud Ready)
-- =============================================================

CREATE TABLE users (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL,
    email           VARCHAR(120) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    role            VARCHAR(20)  NOT NULL DEFAULT 'USER',
    total_points    INT          NOT NULL DEFAULT 0,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_points (total_points DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE matches (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    public_id               VARCHAR(50)  NULL,
    team_a                  VARCHAR(60)  NOT NULL,
    team_b                  VARCHAR(60)  NOT NULL,
    status                  VARCHAR(30)  NOT NULL DEFAULT 'SCHEDULED',
    current_innings_number  TINYINT      NOT NULL DEFAULT 1,
    target_runs             INT          NULL,
    result_text             VARCHAR(255) NULL,
    winner_team             VARCHAR(60)  NULL,
    started_at              TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    ended_at                TIMESTAMP(3) NULL,
    CONSTRAINT uk_matches_public_id UNIQUE (public_id),
    INDEX idx_matches_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE players (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    match_id        BIGINT      NOT NULL,
    team_name       VARCHAR(60) NOT NULL,
    name            VARCHAR(80) NOT NULL,
    batting_order   TINYINT     NOT NULL,
    role            VARCHAR(25) NOT NULL,
    can_bowl        BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_players_match FOREIGN KEY (match_id) REFERENCES matches(id) ON DELETE CASCADE,
    INDEX idx_players_match_team (match_id, team_name, batting_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE innings (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    match_id                BIGINT      NOT NULL,
    innings_number          TINYINT     NOT NULL,
    batting_team            VARCHAR(60) NOT NULL,
    bowling_team            VARCHAR(60) NOT NULL,
    total_runs              INT         NOT NULL DEFAULT 0,
    wickets                 TINYINT     NOT NULL DEFAULT 0,
    legal_balls             INT         NOT NULL DEFAULT 0,
    extras_wides            INT         NOT NULL DEFAULT 0,
    extras_noballs          INT         NOT NULL DEFAULT 0,
    striker_player_id       BIGINT      NULL,
    non_striker_player_id   BIGINT      NULL,
    current_bowler_id       BIGINT      NULL,
    last_bowler_id          BIGINT      NULL,
    status                  VARCHAR(30) NOT NULL DEFAULT 'PRE_INNINGS',
    CONSTRAINT fk_innings_match FOREIGN KEY (match_id) REFERENCES matches(id) ON DELETE CASCADE,
    CONSTRAINT fk_innings_striker FOREIGN KEY (striker_player_id) REFERENCES players(id),
    CONSTRAINT fk_innings_non_striker FOREIGN KEY (non_striker_player_id) REFERENCES players(id),
    CONSTRAINT fk_innings_bowler FOREIGN KEY (current_bowler_id) REFERENCES players(id),
    CONSTRAINT fk_innings_last_bowler FOREIGN KEY (last_bowler_id) REFERENCES players(id),
    CONSTRAINT uk_innings_match_num UNIQUE (match_id, innings_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE balls (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    sequence_number     BIGINT       NOT NULL,
    match_id            BIGINT       NOT NULL,
    innings_id          BIGINT       NOT NULL,
    over_number         TINYINT      NOT NULL,
    ball_in_over        TINYINT      NOT NULL,
    batter_id           BIGINT       NOT NULL,
    non_striker_id      BIGINT       NOT NULL,
    bowler_id           BIGINT       NOT NULL,
    outcome             VARCHAR(20)  NOT NULL,
    runs_off_bat        TINYINT      NOT NULL DEFAULT 0,
    extra_runs          TINYINT      NOT NULL DEFAULT 0,
    total_runs          TINYINT      NOT NULL DEFAULT 0,
    is_legal_delivery   BOOLEAN      NOT NULL DEFAULT TRUE,
    is_wicket           BOOLEAN      NOT NULL DEFAULT FALSE,
    wicket_player_id    BIGINT       NULL,
    commentary_text     TEXT         NOT NULL,
    commentary_source   VARCHAR(20)  NOT NULL DEFAULT 'TEMPLATE',
    created_at          TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    CONSTRAINT uk_balls_sequence UNIQUE (sequence_number),
    CONSTRAINT fk_balls_match FOREIGN KEY (match_id) REFERENCES matches(id) ON DELETE CASCADE,
    CONSTRAINT fk_balls_innings FOREIGN KEY (innings_id) REFERENCES innings(id) ON DELETE CASCADE,
    CONSTRAINT fk_balls_batter FOREIGN KEY (batter_id) REFERENCES players(id),
    CONSTRAINT fk_balls_non_striker FOREIGN KEY (non_striker_id) REFERENCES players(id),
    CONSTRAINT fk_balls_bowler FOREIGN KEY (bowler_id) REFERENCES players(id),
    CONSTRAINT fk_balls_wicket_player FOREIGN KEY (wicket_player_id) REFERENCES players(id),
    INDEX idx_balls_match_seq (match_id, sequence_number),
    INDEX idx_balls_innings_over (innings_id, over_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE predictions (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT       NOT NULL,
    match_id            BIGINT       NOT NULL,
    innings_id          BIGINT       NOT NULL,
    over_number         TINYINT      NOT NULL,
    predicted_bucket    VARCHAR(1)   NOT NULL,
    actual_runs         INT          NULL,
    actual_bucket       VARCHAR(1)   NULL,
    points_awarded      INT          NOT NULL DEFAULT 0,
    status              VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    created_at          TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    settled_at          TIMESTAMP(3) NULL,
    CONSTRAINT fk_pred_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_pred_match FOREIGN KEY (match_id) REFERENCES matches(id) ON DELETE CASCADE,
    CONSTRAINT fk_pred_innings FOREIGN KEY (innings_id) REFERENCES innings(id) ON DELETE CASCADE,
    CONSTRAINT uk_pred_user_innings_over UNIQUE (user_id, innings_id, over_number),
    INDEX idx_pred_innings_over_status (innings_id, over_number, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE chat_messages (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    match_id    BIGINT       NOT NULL,
    user_id     BIGINT       NOT NULL,
    username    VARCHAR(50)  NOT NULL,
    content     VARCHAR(500) NOT NULL,
    created_at  TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    CONSTRAINT fk_chat_match FOREIGN KEY (match_id) REFERENCES matches(id) ON DELETE CASCADE,
    CONSTRAINT fk_chat_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_chat_match_created (match_id, created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE innings_summaries (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    match_id        BIGINT       NOT NULL,
    innings_id      BIGINT       NOT NULL,
    summary_text    TEXT         NOT NULL,
    highlights_json JSON         NOT NULL,
    created_at      TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    CONSTRAINT uk_summary_innings UNIQUE (innings_id),
    CONSTRAINT fk_summary_match FOREIGN KEY (match_id) REFERENCES matches(id) ON DELETE CASCADE,
    CONSTRAINT fk_summary_innings FOREIGN KEY (innings_id) REFERENCES innings(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE simulator_state (
    id                    TINYINT      PRIMARY KEY,
    current_match_id      BIGINT       NULL,
    status                VARCHAR(20)  NOT NULL DEFAULT 'STOPPED',
    tick_interval_ms      INT          NOT NULL DEFAULT 2500,
    next_sequence_number  BIGINT       NOT NULL DEFAULT 1,
    phase                 VARCHAR(30)  NOT NULL DEFAULT 'IDLE',
    phase_until           TIMESTAMP(3) NULL,
    lock_owner            VARCHAR(100) NULL,
    lock_expires_at       TIMESTAMP(3) NULL,
    updated_at            TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO simulator_state (id, status, tick_interval_ms, next_sequence_number, phase)
VALUES (1, 'STOPPED', 2500, 1, 'IDLE');
