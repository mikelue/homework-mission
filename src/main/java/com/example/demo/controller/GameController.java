package com.example.demo.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.LaunchGameRequest;
import com.example.demo.dto.PlayGameRequest;
import com.example.demo.dto.PlayGameResponse;
import com.example.demo.service.GameService;
import com.example.demo.util.SessionContextUtils;

@RestController
public class GameController {

    private final GameService gameService;
    private final SessionContextUtils sessionContextUtils;

    public GameController(GameService gameService, SessionContextUtils sessionContextUtils) {
        this.gameService = gameService;
        this.sessionContextUtils = sessionContextUtils;
    }

    @PostMapping("/launchGame")
    public ResponseEntity<?> launchGame(@RequestBody LaunchGameRequest request) {
        boolean created = gameService.launchGame(sessionContextUtils.getCurrentUserId(), request.gameCode());
        if (!created) {
            return ResponseEntity.badRequest().body(Map.of("code", 1));
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/play")
    public ResponseEntity<PlayGameResponse> play(@RequestBody PlayGameRequest request) {
        int earnedScore = gameService.play(sessionContextUtils.getCurrentUserId(), request.gameCode());
        return ResponseEntity.ok(new PlayGameResponse(earnedScore));
    }
}
