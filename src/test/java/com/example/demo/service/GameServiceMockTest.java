package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import mockit.Expectations;
import mockit.Injectable;
import mockit.Tested;
import mockit.Verifications;
import mockit.integration.junit5.JMockitExtension;
import reactor.util.function.Tuples;

@ExtendWith(JMockitExtension.class)
class GameServiceMockTest {

    @Tested
    private GameService gameService;

    @Injectable
    private MissionService missionService;

    @Injectable
    private GameLaunchService gameLaunchService;

    @Injectable
    private GamePlayService gamePlayService;

    @Test
    void launchGameTriggersMissionUpdateWhenLaunchSucceeds() {
        new Expectations() {{
            gameLaunchService.launchGame(7L, "game-a");
            result = true;
        }};

        boolean launched = gameService.launchGame(7L, "game-a");

        assertTrue(launched);

        new Verifications() {{
            missionService.updateLaunchDifferentGamesMission(7L);
            times = 1;
        }};
    }

    @Test
    void launchGameSkipsMissionUpdateWhenLaunchFails() {
        new Expectations() {{
            gameLaunchService.launchGame(7L, "game-a");
            result = false;
        }};

        boolean launched = gameService.launchGame(7L, "game-a");

        assertFalse(launched);

        new Verifications() {{
            missionService.updateLaunchDifferentGamesMission(anyLong);
            times = 0;
        }};
    }

    @Test
    void playTriggersMissionUpdateOnlyWhenMissionWasMarked() {
        new Expectations() {{
            gamePlayService.play(9L, "game-b");
            result = Tuples.of(488, 1);
        }};

        int score = gameService.play(9L, "game-b");

        assertEquals(488, score);

        new Verifications() {{
            missionService.updatePlayAndScoreMission(9L);
            times = 1;
        }};
    }
}
