package com.streamhub.service;

import com.streamhub.model.StreamingSession;
import com.streamhub.provider.StreamingProvider;
import com.streamhub.provider.amazon.AmazonSession;
import com.streamhub.provider.hbo.HBOSession;
import com.streamhub.provider.netflix.NetflixSession;
import com.streamhub.provider.netflix.VideoQuality;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StreamingServiceTest {

    private AtomicReference<StreamingSession> capturedSession;
    private StreamingService streamingService;

    @BeforeEach
    void setUp() {
        capturedSession = new AtomicReference<>();

        StreamingProvider netflixProvider = session -> {
            capturedSession.set(session);
            return "NETFLIX-ABC12";
        };

        StreamingProvider hboProvider = session -> {
            capturedSession.set(session);
            return "HBO-XYZ99";
        };

        Map<String, StreamingProvider> providers = Map.of(
                "netflix", netflixProvider,
                "hbo", hboProvider
        );
        streamingService = new StreamingService(providers);
    }

    @Test
    void shouldStartStreamingWithNetflixProvider() {
        // Netflix requires quality parameter
        StreamingSession session = new NetflixSession("WITCHER-001", "The Witcher", "geralt-of-rivia", VideoQuality.UHD_4K);

        String sessionId = streamingService.startStreaming("netflix", session);

        assertThat(sessionId).isEqualTo("NETFLIX-ABC12");
        assertThat(capturedSession.get()).isEqualTo(session);
    }

    @Test
    void shouldStartStreamingWithHBOProvider() {
        StreamingSession session = new HBOSession("LOTR-001", "The Lord of the Rings", "frodo-baggins");

        String sessionId = streamingService.startStreaming("hbo", session);

        assertThat(sessionId).isEqualTo("HBO-XYZ99");
        assertThat(capturedSession.get()).isEqualTo(session);
    }

    @Test
    void shouldThrowExceptionForUnknownProvider() {
        StreamingSession session = new AmazonSession("SW-001", "The Mandalorian", "din-djarin");

        assertThatThrownBy(() -> streamingService.startStreaming("disney", session))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unknown provider: disney");
    }

    @Test
    void shouldThrowExceptionWhenProviderIdIsNull() {
        // Netflix requires quality parameter
        StreamingSession session = new NetflixSession("SW-002", "Andor", "cassian-andor", VideoQuality.HD);

        assertThatThrownBy(() -> streamingService.startStreaming(null, session))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Provider ID cannot be null");
    }

    @Test
    void shouldThrowExceptionWhenSessionIsNull() {
        assertThatThrownBy(() -> streamingService.startStreaming("netflix", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Session cannot be null");
    }

    @Test
    void shouldThrowExceptionWhenProvidersMapIsNull() {
        assertThatThrownBy(() -> new StreamingService(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Providers map cannot be null");
    }
}
