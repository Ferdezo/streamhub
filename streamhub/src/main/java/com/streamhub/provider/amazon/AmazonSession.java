package com.streamhub.provider.amazon;

import com.streamhub.model.StreamingSession;

public record AmazonSession(
        String contentId,
        String title,
        String userId
) implements StreamingSession {
}
