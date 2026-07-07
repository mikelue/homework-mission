package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameService {

	private final GameLaunchService gameLaunchService;
	private final GamePlayService gamePlayService;

    private final MissionService missionService;

    public GameService(
            MissionService missionService,
			GameLaunchService gameLaunchService,
			GamePlayService gamePlayService
		) {
        this.missionService = missionService;
		this.gameLaunchService = gameLaunchService;
		this.gamePlayService = gamePlayService;
    }

    public boolean launchGame(Long userId, String gameCode) {
		var launched = gameLaunchService.launchGame(userId, gameCode);

		if (launched) {
			missionService.updateLaunchDifferentGamesMission(userId);
		}

		return launched;
    }

    @Transactional
    public int play(Long userId, String gameCode) {
		var updatedResult = gamePlayService.play(userId, gameCode);

		if (updatedResult.getT2() == 1) {
			missionService.updatePlayAndScoreMission(userId);
		}

		return updatedResult.getT1();
    }
}
