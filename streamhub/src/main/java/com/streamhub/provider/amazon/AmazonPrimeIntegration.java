package com.streamhub.provider.amazon;

import com.streamhub.model.StreamingSession;
import com.streamhub.provider.StreamingProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class AmazonPrimeIntegration implements StreamingProvider {

    private static final Logger log = LoggerFactory.getLogger(AmazonPrimeIntegration.class);

    @Override
    public String startSession(StreamingSession session) {
        log.info("Starting Amazon Prime session: {}", session);
        String sessionId = "PRIME-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        log.info("Session started: {}", sessionId);
        return sessionId;
    }
}
