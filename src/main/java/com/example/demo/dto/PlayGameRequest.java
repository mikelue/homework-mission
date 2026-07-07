package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PlayGameRequest(@JsonProperty("game_code") String gameCode) {
}
