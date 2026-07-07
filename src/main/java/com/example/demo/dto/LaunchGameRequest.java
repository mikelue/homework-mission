package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LaunchGameRequest(@JsonProperty("game_code") String gameCode) {
}
