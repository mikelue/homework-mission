package com.example.demo.dto;

import java.time.Instant;

public record LoginResponse(Long id, Instant time, String sessionId) {
}
