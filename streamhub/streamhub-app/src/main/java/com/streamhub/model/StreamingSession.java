package com.streamhub.model;

public interface StreamingSession {
    String getProviderType();
    String getContentId();
    String getTitle();
    String getUserId();
}
