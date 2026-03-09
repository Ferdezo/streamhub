package com.streamhub.provider.netflix;

import com.streamhub.model.StreamingSession;

public class NetflixSession implements StreamingSession {

    private String providerType = "netflix";
    private String contentId;
    private String title;
    private String userId;
    private VideoQuality quality = VideoQuality.HD;

    public NetflixSession() {}

    public NetflixSession(String providerType, String contentId, String title, String userId, VideoQuality quality) {
        this.providerType = providerType;
        this.contentId = contentId;
        this.title = title;
        this.userId = userId;
        this.quality = quality;
    }

    @Override
    public String getProviderType() {
        return providerType;
    }

    public void setProviderType(String providerType) {
        this.providerType = providerType;
    }

    public NetflixSession withProviderType(String providerType) {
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

    public NetflixSession withContentId(String contentId) {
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

    public NetflixSession withTitle(String title) {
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

    public NetflixSession withUserId(String userId) {
        this.userId = userId;
        return this;
    }

    public VideoQuality getQuality() {
        return quality;
    }

    public void setQuality(VideoQuality quality) {
        this.quality = quality;
    }

    public NetflixSession withQuality(VideoQuality quality) {
        this.quality = quality;
        return this;
    }

    @Override
    public String toString() {
        return "NetflixSession{" +
                "providerType='" + providerType + '\'' +
                ", contentId='" + contentId + '\'' +
                ", title='" + title + '\'' +
                ", userId='" + userId + '\'' +
                ", quality=" + quality +
                '}';
    }
}
