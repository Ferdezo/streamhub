package com.streamhub.web.dto;

public record PlayResponse(
        String sessionId,
        String provider,
        String title,
        String status,
        String quality
) {}
