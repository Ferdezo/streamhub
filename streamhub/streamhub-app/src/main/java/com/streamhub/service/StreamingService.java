package com.streamhub.service;

import com.streamhub.model.StreamingSession;
import com.streamhub.provider.StreamingProvider;

import java.util.Map;
import java.util.Objects;

public class StreamingService {

    private final Map<String, StreamingProvider> providers;

    public StreamingService(Map<String, StreamingProvider> providers) {
        this.providers = Objects.requireNonNull(providers, "Providers map cannot be null");
    }

    public String startStreaming(String providerId, StreamingSession session) {
        Objects.requireNonNull(providerId, "Provider ID cannot be null");
        Objects.requireNonNull(session, "Session cannot be null");

        StreamingProvider provider = providers.get(providerId);
        if (provider == null) {
            throw new IllegalArgumentException("Unknown provider: " + providerId);
        }

        return provider.startSession(session);
    }
}
