package com.streamhub.provider.hbo;

import com.streamhub.model.StreamingSession;

public record HBOSession(
        String contentId,
        String title,
        String userId
) implements StreamingSession {
}
