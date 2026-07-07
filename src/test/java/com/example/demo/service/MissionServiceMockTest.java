package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.example.demo.model.MissionStatus;
import com.example.demo.model.MissionType;
import com.example.demo.projection.MissionProjection;
import com.example.demo.repository.GameLaunchRecordRepository;
import com.example.demo.repository.MissionRepository;
import com.example.demo.repository.UserRepository;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

import mockit.Expectations;
import mockit.Injectable;
import mockit.Tested;
import mockit.Verifications;
import mockit.integration.junit5.JMockitExtension;

@ExtendWith(JMockitExtension.class)
class MissionServiceMockTest {

    @Tested
    private MissionService missionService;

    @Injectable
    private MissionRepository missionRepository;

    @Injectable
    private GameLaunchRecordRepository gameLaunchRecordRepository;

    @Injectable
    private UserRepository userRepository;

    @Test
    void getMissionsReturnsProjectedRows() {
        MissionProjection projection = new MissionProjection() {
            @Override
            public MissionType getMissionType() {
                return MissionType.PLAY_AND_SCORE;
            }

            @Override
            public MissionStatus getStatus() {
                return MissionStatus.PENDING;
            }

            @Override
            public com.fasterxml.jackson.databind.JsonNode getPlayingInfo() {
                return JsonNodeFactory.instance.objectNode().put("current_score", 0);
            }

            @Override
            public Instant getCompletedAt() {
                return null;
            }
        };

        new Expectations() {{
            missionRepository.findAllProjectedByUserId(41L);
            result = List.of(projection);
        }};

        List<MissionProjection> result = missionService.getMissions(41L);

        assertEquals(1, result.size());
        assertSame(projection, result.get(0));
    }

    @Test
    void updateMethodsAlsoCheckRewardCompletion() {
        missionService.updateLaunchDifferentGamesMission(41L);
        missionService.updatePlayAndScoreMission(41L);
        missionService.updateConsecutiveLogin(41L);

        new Verifications() {{
            missionRepository.updateLaunchDifferentGamesProgress(41L);
            times = 1;

            missionRepository.updatePlayAndScoreProgress(41L);
            times = 1;

            missionRepository.updateConsecutiveLoginProgress(41L);
            times = 1;

            userRepository.rewardIfAllMissionsCompleted(41L);
            times = 3;
        }};
    }
}
