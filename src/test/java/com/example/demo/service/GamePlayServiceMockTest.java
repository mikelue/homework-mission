package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.Game;
import com.example.demo.model.GameLaunchRecord;
import com.example.demo.model.GamePlayRecord;
import com.example.demo.repository.GameLaunchRecordRepository;
import com.example.demo.repository.GamePlayRecordRepository;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.MissionRepository;

import mockit.Expectations;
import mockit.Injectable;
import mockit.Tested;
import mockit.Verifications;
import mockit.integration.junit5.JMockitExtension;
import reactor.util.function.Tuple2;

@ExtendWith(JMockitExtension.class)
class GamePlayServiceMockTest {

    @Tested
    private GamePlayService gamePlayService;

    @Injectable
    private GameLaunchRecordRepository gameLaunchRecordRepository;

    @Injectable
    private GamePlayRecordRepository gamePlayRecordRepository;

    @Injectable
    private GameRepository gameRepository;

    @Injectable
    private MissionRepository missionRepository;

    @Test
    void playUpdatesScoresCreatesPlayRecordAndMarksMission() {
        Game game = Game.builder().id(5L).gameCode("game-a").build();
        GameLaunchRecord launchRecord = GameLaunchRecord.builder().id(17L).game(game).build();

        new Expectations() {{
            gameRepository.findByGameCode("game-a");
            result = Optional.of(game);

            gameLaunchRecordRepository.findByUserIdAndGameId(13L, 5L);
            result = Optional.of(launchRecord);

            missionRepository.markRefreshedForPendingMission(13L, "PLAY_AND_SCORE");
            result = 1;
        }};

        Tuple2<Integer, Integer> result = gamePlayService.play(13L, "game-a");

        assertTrue(result.getT1() >= 300 && result.getT1() <= 600);
        assertEquals(1, result.getT2());

        new Verifications() {{
            int capturedScore;
            GamePlayRecord savedRecord;

            gameLaunchRecordRepository.addTotalScoreById(17L, capturedScore = withCapture());
            times = 1;

            gamePlayRecordRepository.save(savedRecord = withCapture());
            times = 1;

            assertEquals(capturedScore, savedRecord.getScore());
            assertEquals(launchRecord, savedRecord.getGameLaunchRecord());
        }};
    }

    @Test
    void playThrowsBadRequestWhenGameWasNotLaunched() {
        Game game = Game.builder().id(5L).gameCode("game-a").build();

        new Expectations() {{
            gameRepository.findByGameCode("game-a");
            result = Optional.of(game);

            gameLaunchRecordRepository.findByUserIdAndGameId(13L, 5L);
            result = Optional.empty();
        }};

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> gamePlayService.play(13L, "game-a"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }
}
