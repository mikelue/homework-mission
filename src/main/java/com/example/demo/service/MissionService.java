package com.example.demo.service;

import java.util.List;

import com.example.demo.projection.MissionProjection;
import com.example.demo.repository.GameLaunchRecordRepository;
import com.example.demo.repository.MissionRepository;
import com.example.demo.repository.UserRepository;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MissionService {

    private final MissionRepository missionRepository;
    private final UserRepository userRepository;

    public MissionService(
            MissionRepository missionRepository,
            GameLaunchRecordRepository gameLaunchRecordRepository,
            UserRepository userRepository) {
        this.missionRepository = missionRepository;
        this.userRepository = userRepository;
    }

    public List<MissionProjection> getMissions(Long userId) {
        return missionRepository.findAllProjectedByUserId(userId);
    }

    @Async
    @Transactional
    public void updateLaunchDifferentGamesMission(Long userId) {
        missionRepository.updateLaunchDifferentGamesProgress(userId);
        userRepository.rewardIfAllMissionsCompleted(userId);
    }

    @Async
    @Transactional
    public void updatePlayAndScoreMission(Long userId) {
        missionRepository.updatePlayAndScoreProgress(userId);
        userRepository.rewardIfAllMissionsCompleted(userId);
    }

    @Async
    @Transactional
    public void updateConsecutiveLogin(Long userId) {
        missionRepository.updateConsecutiveLoginProgress(userId);
        userRepository.rewardIfAllMissionsCompleted(userId);
    }
}
