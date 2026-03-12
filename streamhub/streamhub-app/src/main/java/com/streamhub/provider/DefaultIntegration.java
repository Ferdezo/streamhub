package com.streamhub.provider;

import com.streamhub.model.StreamingSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class DefaultIntegration implements StreamingProvider {

    private static final Logger log = LoggerFactory.getLogger(DefaultIntegration.class);

    private final String providerName;
    private final String sessionPrefix;

    public DefaultIntegration(String providerName) {
        this.providerName = providerName;
        this.sessionPrefix = providerName.toUpperCase().replaceAll("[^A-Z]", "");
    }

    @Override
    public String startSession(StreamingSession session) {
        log.info("Starting {} session: {}", providerName, session);
        String sessionId = sessionPrefix + "-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        log.info("Session started: {}", sessionId);
        return sessionId;
    }
}
