package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PlayGameResponse(@JsonProperty("earned_score") Integer earnedScore) {
}
