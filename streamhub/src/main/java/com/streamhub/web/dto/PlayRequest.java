package com.streamhub.web.dto;

public record PlayRequest(
        String provider,
        String contentId,
        String title,
        String userId,
        String quality
) {}
