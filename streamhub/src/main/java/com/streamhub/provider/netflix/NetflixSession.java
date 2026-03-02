package com.streamhub.provider.netflix;

import com.streamhub.model.StreamingSession;

public record NetflixSession(
        String contentId,
        String title,
        String userId
) implements StreamingSession {
}
