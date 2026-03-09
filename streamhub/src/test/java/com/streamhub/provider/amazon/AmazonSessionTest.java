package com.streamhub.provider.amazon;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AmazonSessionTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldCreateSessionWithBuilder() {
        AmazonSession session = new AmazonSession()
                .withProviderType("amazon")
                .withContentId("EXPANSE-001")
                .withTitle("The Expanse")
                .withUserId("james-holden");

        assertThat(session.getProviderType()).isEqualTo("amazon");
        assertThat(session.getContentId()).isEqualTo("EXPANSE-001");
        assertThat(session.getTitle()).isEqualTo("The Expanse");
        assertThat(session.getUserId()).isEqualTo("james-holden");
    }

    @Test
    void shouldSerializeToJson() throws Exception {
        AmazonSession session = new AmazonSession()
                .withProviderType("amazon")
                .withContentId("RINGS-001")
                .withTitle("The Rings of Power")
                .withUserId("galadriel");

        String json = objectMapper.writeValueAsString(session);

        assertThat(json).contains("\"providerType\":\"amazon\"");
        assertThat(json).contains("\"contentId\":\"RINGS-001\"");
        assertThat(json).contains("\"title\":\"The Rings of Power\"");
        assertThat(json).contains("\"userId\":\"galadriel\"");
    }

    @Test
    void shouldDeserializeFromJson() throws Exception {
        String json = """
                {
                    "providerType": "amazon",
                    "contentId": "FALLOUT-001",
                    "title": "Fallout",
                    "userId": "vault-dweller"
                }
                """;

        AmazonSession session = objectMapper.readValue(json, AmazonSession.class);

        assertThat(session.getProviderType()).isEqualTo("amazon");
        assertThat(session.getContentId()).isEqualTo("FALLOUT-001");
        assertThat(session.getTitle()).isEqualTo("Fallout");
        assertThat(session.getUserId()).isEqualTo("vault-dweller");
    }
}
