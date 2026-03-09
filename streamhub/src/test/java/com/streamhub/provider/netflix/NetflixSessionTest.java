package com.streamhub.provider.netflix;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NetflixSessionTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldCreateSessionWithBuilder() {
        NetflixSession session = new NetflixSession()
                .withProviderType("netflix")
                .withContentId("WITCHER-001")
                .withTitle("The Witcher")
                .withUserId("geralt-of-rivia");

        assertThat(session.getProviderType()).isEqualTo("netflix");
        assertThat(session.getContentId()).isEqualTo("WITCHER-001");
        assertThat(session.getTitle()).isEqualTo("The Witcher");
        assertThat(session.getUserId()).isEqualTo("geralt-of-rivia");
    }

    @Test
    void shouldSerializeToJson() throws Exception {
        NetflixSession session = new NetflixSession()
                .withProviderType("netflix")
                .withContentId("LOTR-001")
                .withTitle("The Lord of the Rings")
                .withUserId("frodo-baggins");

        String json = objectMapper.writeValueAsString(session);

        assertThat(json).contains("\"providerType\":\"netflix\"");
        assertThat(json).contains("\"contentId\":\"LOTR-001\"");
        assertThat(json).contains("\"title\":\"The Lord of the Rings\"");
        assertThat(json).contains("\"userId\":\"frodo-baggins\"");
    }

    @Test
    void shouldDeserializeFromJson() throws Exception {
        String json = """
                {
                    "providerType": "netflix",
                    "contentId": "SW-001",
                    "title": "The Mandalorian",
                    "userId": "din-djarin"
                }
                """;

        NetflixSession session = objectMapper.readValue(json, NetflixSession.class);

        assertThat(session.getProviderType()).isEqualTo("netflix");
        assertThat(session.getContentId()).isEqualTo("SW-001");
        assertThat(session.getTitle()).isEqualTo("The Mandalorian");
        assertThat(session.getUserId()).isEqualTo("din-djarin");
    }
}
