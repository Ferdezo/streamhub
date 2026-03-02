package com.streamhub.provider.netflix;

import com.streamhub.model.StreamingSession;

public record NetflixSession(
        String contentId,
        String title,
        String userId,
        VideoQuality quality  // Netflix-specific field
) implements StreamingSession {
}
