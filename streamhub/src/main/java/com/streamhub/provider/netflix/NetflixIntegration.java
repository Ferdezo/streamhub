package com.streamhub.provider.netflix;

import com.streamhub.model.StreamingSession;
import com.streamhub.provider.StreamingProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class NetflixIntegration implements StreamingProvider {

    private static final Logger log = LoggerFactory.getLogger(NetflixIntegration.class);

    @Override
    public String startSession(StreamingSession session) {
        log.info("Starting streaming session for {} on Netflix...", session.title());
        log.debug("Netflix session details - contentId: {}, userId: {}, quality: {}",
                session.contentId(), session.userId(), session.quality());

        String sessionId = "NETFLIX-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        log.info("Session started: {}", sessionId);
        return sessionId;
    }
}
