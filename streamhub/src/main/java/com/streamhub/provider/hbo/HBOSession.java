package com.streamhub.provider.hbo;

import com.streamhub.model.StreamingSession;

public class HBOSession implements StreamingSession {

    private String providerType = "hbo";
    private String contentId;
    private String title;
    private String userId;

    public HBOSession() {}

    public HBOSession(String providerType, String contentId, String title, String userId) {
        this.providerType = providerType;
        this.contentId = contentId;
        this.title = title;
        this.userId = userId;
    }

    @Override
    public String getProviderType() {
        return providerType;
    }

    public void setProviderType(String providerType) {
        this.providerType = providerType;
    }

    public HBOSession withProviderType(String providerType) {
        this.providerType = providerType;
        return this;
    }

    @Override
    public String getContentId() {
        return contentId;
    }

    public void setContentId(String contentId) {
        this.contentId = contentId;
    }

    public HBOSession withContentId(String contentId) {
        this.contentId = contentId;
        return this;
    }

    @Override
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public HBOSession withTitle(String title) {
        this.title = title;
        return this;
    }

    @Override
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public HBOSession withUserId(String userId) {
        this.userId = userId;
        return this;
    }

    @Override
    public String toString() {
        return "HBOSession{" +
                "providerType='" + providerType + '\'' +
                ", contentId='" + contentId + '\'' +
                ", title='" + title + '\'' +
                ", userId='" + userId + '\'' +
                '}';
    }
}
