package com.streamhub.web.dto;

import com.streamhub.model.StreamingSession;

public record PlayResponse(
        String sessionId,
        String status,
        StreamingSession session
) {}
