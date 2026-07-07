package com.example.demo.projection;

import java.time.Instant;

import com.example.demo.model.MissionStatus;
import com.example.demo.model.MissionType;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;

public interface MissionProjection {

    @JsonProperty("mission_type")
    MissionType getMissionType();

    MissionStatus getStatus();

    @JsonProperty("playing_info")
    JsonNode getPlayingInfo();

    @JsonProperty("completed_at")
    Instant getCompletedAt();
}
