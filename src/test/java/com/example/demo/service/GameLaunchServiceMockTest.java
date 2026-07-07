package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.example.demo.model.Game;
import com.example.demo.model.GameLaunchRecord;
import com.example.demo.repository.GameLaunchRecordRepository;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.MissionRepository;

import mockit.Expectations;
import mockit.Injectable;
import mockit.Tested;
import mockit.Verifications;
import mockit.integration.junit5.JMockitExtension;

@ExtendWith(JMockitExtension.class)
class GameLaunchServiceMockTest {

    @Tested
    private GameLaunchService gameLaunchService;

    @Injectable
    private GameLaunchRecordRepository gameLaunchRecordRepository;

    @Injectable
    private GameRepository gameRepository;

    @Injectable
    private MissionRepository missionRepository;

    @Test
    void launchGameSavesLaunchRecordAndMarksMission() {
        Game game = Game.builder().id(3L).gameCode("game-a").build();

        new Expectations() {{
            gameRepository.findByGameCode("game-a");
            result = Optional.of(game);

            gameLaunchRecordRepository.existsByUserIdAndGameId(11L, 3L);
            result = false;
        }};

        boolean launched = gameLaunchService.launchGame(11L, "game-a");

        assertTrue(launched);

        new Verifications() {{
            GameLaunchRecord savedRecord;

            gameLaunchRecordRepository.save(savedRecord = withCapture());
            times = 1;

            assertSame(game, savedRecord.getGame());
            assertEquals(11L, savedRecord.getUser().getId());

            missionRepository.markRefreshedForPendingMission(11L, "LAUNCH_DIFFERENT_GAMES");
            times = 1;
        }};
    }

    @Test
    void launchGameReturnsFalseWhenLaunchAlreadyExists() {
        Game game = Game.builder().id(3L).gameCode("game-a").build();

        new Expectations() {{
            gameRepository.findByGameCode("game-a");
            result = Optional.of(game);

            gameLaunchRecordRepository.existsByUserIdAndGameId(11L, 3L);
            result = true;
        }};

        boolean launched = gameLaunchService.launchGame(11L, "game-a");

        assertFalse(launched);

        new Verifications() {{
            gameLaunchRecordRepository.save((GameLaunchRecord) any);
            times = 0;

            missionRepository.markRefreshedForPendingMission(anyLong, anyString);
            times = 0;
        }};
    }
}
