package com.streamhub.provider.hbo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HBOSessionTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldCreateSessionWithBuilder() {
        HBOSession session = new HBOSession()
                .withProviderType("hbo")
                .withContentId("GOT-001")
                .withTitle("Game of Thrones")
                .withUserId("jon-snow");

        assertThat(session.getProviderType()).isEqualTo("hbo");
        assertThat(session.getContentId()).isEqualTo("GOT-001");
        assertThat(session.getTitle()).isEqualTo("Game of Thrones");
        assertThat(session.getUserId()).isEqualTo("jon-snow");
    }

    @Test
    void shouldSerializeToJson() throws Exception {
        HBOSession session = new HBOSession()
                .withProviderType("hbo")
                .withContentId("LOTR-001")
                .withTitle("The Lord of the Rings")
                .withUserId("samwise-gamgee");

        String json = objectMapper.writeValueAsString(session);

        assertThat(json).contains("\"providerType\":\"hbo\"");
        assertThat(json).contains("\"contentId\":\"LOTR-001\"");
        assertThat(json).contains("\"title\":\"The Lord of the Rings\"");
        assertThat(json).contains("\"userId\":\"samwise-gamgee\"");
    }

    @Test
    void shouldDeserializeFromJson() throws Exception {
        String json = """
                {
                    "providerType": "hbo",
                    "contentId": "HOTD-001",
                    "title": "House of the Dragon",
                    "userId": "daemon-targaryen"
                }
                """;

        HBOSession session = objectMapper.readValue(json, HBOSession.class);

        assertThat(session.getProviderType()).isEqualTo("hbo");
        assertThat(session.getContentId()).isEqualTo("HOTD-001");
        assertThat(session.getTitle()).isEqualTo("House of the Dragon");
        assertThat(session.getUserId()).isEqualTo("daemon-targaryen");
    }
}
