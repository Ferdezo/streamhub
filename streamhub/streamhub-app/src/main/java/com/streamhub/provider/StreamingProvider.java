package com.streamhub.provider;

import com.streamhub.model.StreamingSession;

public interface StreamingProvider {
    String startSession(StreamingSession session);
}
