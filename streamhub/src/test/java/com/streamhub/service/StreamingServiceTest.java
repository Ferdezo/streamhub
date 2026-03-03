package com.streamhub.service;

import com.streamhub.generated.AmazonSession;
import com.streamhub.generated.HBOSession;
import com.streamhub.generated.NetflixSession;
import com.streamhub.generated.VideoQuality;
import com.streamhub.model.StreamingSession;
import com.streamhub.provider.StreamingProvider;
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
        NetflixSession session = new NetflixSession()
                .withProviderType("netflix")
                .withContentId("WITCHER-001")
                .withTitle("The Witcher")
                .withUserId("geralt-of-rivia")

        String sessionId = streamingService.startStreaming("netflix", session);

        assertThat(sessionId).isEqualTo("NETFLIX-ABC12");
        NetflixSession captured = (NetflixSession) capturedSession.get();
        assertThat(captured.getContentId()).isEqualTo("WITCHER-001");
        assertThat(captured.getTitle()).isEqualTo("The Witcher");
        assertThat(captured.getUserId()).isEqualTo("geralt-of-rivia");
    }

    @Test
    void shouldStartStreamingWithHBOProvider() {
        HBOSession session = new HBOSession()
                .withProviderType("hbo")
                .withContentId("LOTR-001")
                .withTitle("The Lord of the Rings")
                .withUserId("frodo-baggins");

        String sessionId = streamingService.startStreaming("hbo", session);

        assertThat(sessionId).isEqualTo("HBO-XYZ99");
        assertThat(capturedSession.get().getContentId()).isEqualTo("LOTR-001");
        assertThat(capturedSession.get().getTitle()).isEqualTo("The Lord of the Rings");
        assertThat(capturedSession.get().getUserId()).isEqualTo("frodo-baggins");
    }

    @Test
    void shouldThrowExceptionForUnknownProvider() {
        AmazonSession session = new AmazonSession()
                .withProviderType("amazon")
                .withContentId("SW-001")
                .withTitle("The Mandalorian")
                .withUserId("din-djarin");

        assertThatThrownBy(() -> streamingService.startStreaming("disney", session))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unknown provider: disney");
    }

    @Test
    void shouldThrowExceptionWhenProviderIdIsNull() {
        NetflixSession session = new NetflixSession()
                .withProviderType("netflix")
                .withContentId("SW-002")
                .withTitle("Andor")
                .withUserId("cassian-andor")
                .withQuality(VideoQuality.HD);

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
