package com.example.demo.service;

import com.example.demo.model.Mission;
import com.example.demo.model.MissionId;
import com.example.demo.model.MissionType;
import com.example.demo.model.User;
import com.example.demo.repository.MissionRepository;
import com.example.demo.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MissionInitializationService {
    private final MissionRepository missionRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public MissionInitializationService(
            MissionRepository missionRepository,
            UserRepository userRepository,
            ObjectMapper objectMapper) {
        this.missionRepository = missionRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Async
    @Transactional
    public void initializeMissions(Long userId) {
        User user = userRepository.findWithLockById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        if (Boolean.TRUE.equals(user.getHasMission())) {
            return;
        }

        missionRepository.saveAll(List.of(
                buildConsecutiveLoginMission(user),
                buildLaunchDifferentGamesMission(user),
                buildPlayAndScoreMission(user)));

        user.setHasMission(true);
        userRepository.save(user);
    }

    @Async
    @Transactional
    public void initializeMissions(Long userId, Runnable otherProcess) {
		initializeMissions(userId);
		otherProcess.run();
    }

    private Mission buildConsecutiveLoginMission(User user) {
        ObjectNode playingInfo = objectMapper.createObjectNode();
        playingInfo.put("current_days", 0);

        return Mission.builder()
                .id(new MissionId(user.getId(), MissionType.CONSECUTIVE_LOGIN))
                .user(user)
                .playingInfo(playingInfo)
                .build();
    }

    private Mission buildLaunchDifferentGamesMission(User user) {
        ObjectNode playingInfo = objectMapper.createObjectNode();
        playingInfo.put("launched_game_count", 0);

        return Mission.builder()
                .id(new MissionId(user.getId(), MissionType.LAUNCH_DIFFERENT_GAMES))
                .user(user)
                .playingInfo(playingInfo)
                .build();
    }

    private Mission buildPlayAndScoreMission(User user) {
        ObjectNode playingInfo = objectMapper.createObjectNode();
        playingInfo.put("current_score", 0);
        playingInfo.put("play_session_count", 0);

        return Mission.builder()
                .id(new MissionId(user.getId(), MissionType.PLAY_AND_SCORE))
                .user(user)
                .playingInfo(playingInfo)
                .build();
    }
}
