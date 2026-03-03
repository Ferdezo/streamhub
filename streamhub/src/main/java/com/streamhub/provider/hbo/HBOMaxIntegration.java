package com.streamhub.provider.hbo;

import com.streamhub.model.StreamingSession;
import com.streamhub.provider.StreamingProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class HBOMaxIntegration implements StreamingProvider {

    private static final Logger log = LoggerFactory.getLogger(HBOMaxIntegration.class);

    @Override
    public String startSession(StreamingSession session) {
        log.info("Starting HBO Max session: {}", session);
        String sessionId = "HBO-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        log.info("Session started: {}", sessionId);
        return sessionId;
    }
}
