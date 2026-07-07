package com.example.demo.service;

import com.example.demo.model.Game;
import com.example.demo.model.GameLaunchRecord;
import com.example.demo.model.GamePlayRecord;
import com.example.demo.model.MissionType;
import com.example.demo.repository.GameLaunchRecordRepository;
import com.example.demo.repository.GamePlayRecordRepository;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.MissionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.ThreadLocalRandom;

import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

@Service
public class GamePlayService {
	@Autowired
    private GameLaunchRecordRepository gameLaunchRecordRepository;

	@Autowired
    private GamePlayRecordRepository gamePlayRecordRepository;

	@Autowired
    private GameRepository gameRepository;

	@Autowired
    private MissionRepository missionRepository;

	public GamePlayService() {}

    @Transactional
    public Tuple2<Integer, Integer> play(Long userId, String gameCode) {
        Game game = getRequiredGame(gameCode);

        GameLaunchRecord gameLaunchRecord = gameLaunchRecordRepository.findByUserIdAndGameId(userId, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game has not been launched."));

        int earnedScore = ThreadLocalRandom.current().nextInt(300, 601);

        gameLaunchRecordRepository.addTotalScoreById(gameLaunchRecord.getId(), earnedScore);

        gamePlayRecordRepository.save(GamePlayRecord.builder()
                .gameLaunchRecord(gameLaunchRecord)
                .score(earnedScore)
                .build());

		var updatedMission = missionRepository.markRefreshedForPendingMission(userId, MissionType.PLAY_AND_SCORE.name());

		return Tuples.of(
			earnedScore, updatedMission
		);
    }

    private Game getRequiredGame(String gameCode) {
        return gameRepository.findByGameCode(gameCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found."));
    }
}
