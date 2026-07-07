package com.example.demo.service;

import com.example.demo.model.Game;
import com.example.demo.model.GameLaunchRecord;
import com.example.demo.model.MissionType;
import com.example.demo.model.User;
import com.example.demo.repository.GameLaunchRecordRepository;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.MissionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GameLaunchService {
	@Autowired
    private GameLaunchRecordRepository gameLaunchRecordRepository;

	@Autowired
    private GameRepository gameRepository;

	@Autowired
    private MissionRepository missionRepository;

	public GameLaunchService() {}

    @Transactional
    public boolean launchGame(Long userId, String gameCode) {
        User user = setupUser(userId);
        Game game = getRequiredGame(gameCode);

        if (gameLaunchRecordRepository.existsByUserIdAndGameId(userId, game.getId())) {
            return false;
        }

        gameLaunchRecordRepository.save(GameLaunchRecord.builder()
                .user(user)
                .game(game)
                .build());
        missionRepository.markRefreshedForPendingMission(userId, MissionType.LAUNCH_DIFFERENT_GAMES.name());

        return true;
    }

    private Game getRequiredGame(String gameCode) {
        return gameRepository.findByGameCode(gameCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found."));
    }

    private User setupUser(Long userId) {
        var user = new User();
        user.setId(userId);
        return user;
    }
}
