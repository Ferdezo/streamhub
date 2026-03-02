package com.streamhub.model;

import com.streamhub.provider.netflix.VideoQuality;

public interface StreamingSession {
    String contentId();
    String title();
    String userId();
    default VideoQuality quality() {
        return VideoQuality.AUTO;
    }

}
