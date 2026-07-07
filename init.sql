SET NAMES utf8mb4;
SET time_zone = '+00:00';

CREATE TABLE IF NOT EXISTS users (
    id BIGINT  NOT NULL AUTO_INCREMENT,
    account VARCHAR(64) NOT NULL,
    password VARCHAR(512) NULL,
	total_reward INT NOT NULL DEFAULT 0,
    has_mission BIT NOT NULL DEFAULT 0,
    mission_completed BIT NOT NULL DEFAULT 0,
    first_login_time DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_account (account)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS user_login_record (
    id BIGINT  NOT NULL AUTO_INCREMENT,
    user_id BIGINT  NOT NULL,
    login_date DATE NOT NULL,
    logged_in_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_login_record_user_login_date (user_id, login_date),
    UNIQUE KEY idx_user_login_record_user_logged_in_at (user_id, logged_in_at),
    CONSTRAINT fk_user_login_record_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS games (
    id BIGINT  NOT NULL AUTO_INCREMENT,
    game_code VARCHAR(64) NOT NULL,
    game_name VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_games_game_code (game_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS game_launch_record (
    id BIGINT  NOT NULL AUTO_INCREMENT,
    user_id BIGINT  NOT NULL,
    game_id BIGINT  NOT NULL,
    total_score INT NOT NULL DEFAULT 0,
    launched_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
	UNIQUE KEY uk_user_id_game_id (user_id, game_id),
    KEY idx_game_launch_record_user_launched_at (user_id, launched_at),
    CONSTRAINT fk_game_launch_record_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_game_launch_record_game
        FOREIGN KEY (game_id) REFERENCES games(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS games_play_record (
    id BIGINT  NOT NULL AUTO_INCREMENT,
	game_launch_id BIGINT NOT NULL,
    score INT NOT NULL,
	created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_games_play_record_game_launch
        FOREIGN KEY (game_launch_id) REFERENCES game_launch_record(id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS missions (
    user_id BIGINT  NOT NULL,
    mission_type ENUM(
        'CONSECUTIVE_LOGIN',
        'LAUNCH_DIFFERENT_GAMES',
        'PLAY_AND_SCORE'
    ) NOT NULL,
	playing_info JSON,
	refreshed BIT NOT NULL DEFAULT 0,
    status ENUM('PENDING', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
    completed_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, mission_type),
    CONSTRAINT fk_missions_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);
