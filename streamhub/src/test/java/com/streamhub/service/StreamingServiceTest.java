package com.streamhub.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.streamhub.model.StreamingSession;
import com.streamhub.provider.StreamingProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.reflections.Reflections;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StreamingServiceTest {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final List<Class<? extends StreamingSession>> SESSION_IMPLEMENTATIONS =
            new Reflections("com.streamhub").getSubTypesOf(StreamingSession.class).stream().toList();

    private AtomicReference<StreamingSession> capturedSession;
    private StreamingService streamingService;

    @BeforeEach
    void setUp() {
        capturedSession = new AtomicReference<>();

        StreamingProvider mockProvider = session -> {
            capturedSession.set(session);
            return "SESSION-" + session.getProviderType().toUpperCase();
        };

        Map<String, StreamingProvider> providers = new ConcurrentHashMap<>();
        SESSION_IMPLEMENTATIONS.forEach(impl -> {
            try {
                StreamingSession instance = impl.getDeclaredConstructor().newInstance();
                providers.put(instance.getProviderType(), mockProvider);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        streamingService = new StreamingService(providers);
    }

    @TestFactory
    Stream<DynamicTest> shouldStartStreamingForAllDiscoveredSessions() {
        return SESSION_IMPLEMENTATIONS.stream()
                .map(sessionClass -> DynamicTest.dynamicTest(
                        sessionClass.getSimpleName(),
                        () -> {
                            StreamingSession session = createSession(sessionClass, "WITCHER-001", "The Witcher", "geralt-of-rivia");

                            String sessionId = streamingService.startStreaming(session.getProviderType(), session);

                            assertThat(sessionId).isEqualTo("SESSION-" + session.getProviderType().toUpperCase());
                            assertThat(capturedSession.get().getContentId()).isEqualTo("WITCHER-001");
                            assertThat(capturedSession.get().getTitle()).isEqualTo("The Witcher");
                            assertThat(capturedSession.get().getUserId()).isEqualTo("geralt-of-rivia");
                        }
                ));
    }

    @TestFactory
    Stream<DynamicTest> shouldSerializeAndDeserializeAllDiscoveredSessions() {
        return SESSION_IMPLEMENTATIONS.stream()
                .map(sessionClass -> DynamicTest.dynamicTest(
                        sessionClass.getSimpleName(),
                        () -> {
                            StreamingSession session = createSession(sessionClass, "LOTR-001", "The Lord of the Rings", "frodo-baggins");

                            String json = objectMapper.writeValueAsString(session);
                            StreamingSession deserialized = objectMapper.readValue(json, sessionClass);

                            assertThat(deserialized.getContentId()).isEqualTo("LOTR-001");
                            assertThat(deserialized.getTitle()).isEqualTo("The Lord of the Rings");
                            assertThat(deserialized.getUserId()).isEqualTo("frodo-baggins");
                        }
                ));
    }

    @TestFactory
    Stream<DynamicTest> shouldHaveDefaultProviderTypeForAllDiscoveredSessions() {
        return SESSION_IMPLEMENTATIONS.stream()
                .map(sessionClass -> DynamicTest.dynamicTest(
                        sessionClass.getSimpleName(),
                        () -> {
                            StreamingSession session = sessionClass.getDeclaredConstructor().newInstance();

                            assertThat(session.getProviderType()).isNotNull().isNotEmpty();
                        }
                ));
    }

    @Test
    void shouldDiscoverAtLeastOneSessionImplementation() {
        assertThat(SESSION_IMPLEMENTATIONS).isNotEmpty();
    }

    @Test
    void shouldThrowExceptionForUnknownProvider() {
        StreamingSession session = createAnySession("SW-001", "The Mandalorian", "din-djarin");

        assertThatThrownBy(() -> streamingService.startStreaming("unknown-provider", session))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unknown provider: unknown-provider");
    }

    @Test
    void shouldThrowExceptionWhenProviderIdIsNull() {
        StreamingSession session = createAnySession("SW-002", "Andor", "cassian-andor");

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

    private StreamingSession createAnySession(String contentId, String title, String userId) {
        return createSession(SESSION_IMPLEMENTATIONS.getFirst(), contentId, title, userId);
    }

    private StreamingSession createSession(Class<? extends StreamingSession> sessionClass,
                                           String contentId, String title, String userId) {
        try {
            Object session = sessionClass.getDeclaredConstructor().newInstance();
            sessionClass.getMethod("withContentId", String.class).invoke(session, contentId);
            sessionClass.getMethod("withTitle", String.class).invoke(session, title);
            sessionClass.getMethod("withUserId", String.class).invoke(session, userId);
            return (StreamingSession) session;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create session: " + sessionClass.getSimpleName(), e);
        }
    }
}
