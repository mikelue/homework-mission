-- Accounts: player-1, player-2, and player-3
-- Password: playpass
INSERT INTO users (account, password, total_reward)
VALUES
    ('player-1', '{bcrypt}$2b$12$/jA7TUDdYWYUPj8EaVjPCeM9JiM0XRZMBm2gy1u8LMixDMCfbqfpK', 0),
    ('player-2', '{bcrypt}$2b$12$/jA7TUDdYWYUPj8EaVjPCeM9JiM0XRZMBm2gy1u8LMixDMCfbqfpK', 0),
    ('player-3', '{bcrypt}$2b$12$/jA7TUDdYWYUPj8EaVjPCeM9JiM0XRZMBm2gy1u8LMixDMCfbqfpK', 0)
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    total_reward = VALUES(total_reward);

INSERT INTO games (game_code, game_name)
VALUES
    ('game-01', 'Game 01'),
    ('game-02', 'Game 02'),
    ('game-03', 'Game 03'),
    ('game-04', 'Game 04'),
    ('game-05', 'Game 05'),
    ('game-06', 'Game 06'),
    ('game-07', 'Game 07'),
    ('game-08', 'Game 08'),
    ('game-09', 'Game 09'),
    ('game-10', 'Game 10')
ON DUPLICATE KEY UPDATE
    game_name = VALUES(game_name);
