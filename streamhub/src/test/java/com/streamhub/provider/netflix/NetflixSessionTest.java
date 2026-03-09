package com.streamhub.provider.netflix;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class NetflixSessionTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldCreateSessionWithBuilder() {
        NetflixSession session = new NetflixSession()
                .withProviderType("netflix")
                .withContentId("WITCHER-001")
                .withTitle("The Witcher")
                .withUserId("geralt-of-rivia")
                .withQuality(VideoQuality.UHD_4K);

        assertThat(session.getProviderType()).isEqualTo("netflix");
        assertThat(session.getContentId()).isEqualTo("WITCHER-001");
        assertThat(session.getTitle()).isEqualTo("The Witcher");
        assertThat(session.getUserId()).isEqualTo("geralt-of-rivia");
        assertThat(session.getQuality()).isEqualTo(VideoQuality.UHD_4K);
    }

    @Test
    void shouldHaveDefaultQuality() {
        NetflixSession session = new NetflixSession();

        assertThat(session.getQuality()).isEqualTo(VideoQuality.HD);
    }

    @ParameterizedTest
    @EnumSource(VideoQuality.class)
    void shouldAcceptAllQualityValues(VideoQuality quality) {
        NetflixSession session = new NetflixSession().withQuality(quality);

        assertThat(session.getQuality()).isEqualTo(quality);
    }

    @Test
    void shouldSerializeToJson() throws Exception {
        NetflixSession session = new NetflixSession()
                .withProviderType("netflix")
                .withContentId("LOTR-001")
                .withTitle("The Lord of the Rings")
                .withUserId("frodo-baggins")
                .withQuality(VideoQuality.FULL_HD);

        String json = objectMapper.writeValueAsString(session);

        assertThat(json).contains("\"providerType\":\"netflix\"");
        assertThat(json).contains("\"contentId\":\"LOTR-001\"");
        assertThat(json).contains("\"title\":\"The Lord of the Rings\"");
        assertThat(json).contains("\"userId\":\"frodo-baggins\"");
        assertThat(json).contains("\"quality\":\"FULL_HD\"");
    }

    @Test
    void shouldDeserializeFromJson() throws Exception {
        String json = """
                {
                    "providerType": "netflix",
                    "contentId": "SW-001",
                    "title": "The Mandalorian",
                    "userId": "din-djarin",
                    "quality": "UHD_4K"
                }
                """;

        NetflixSession session = objectMapper.readValue(json, NetflixSession.class);

        assertThat(session.getProviderType()).isEqualTo("netflix");
        assertThat(session.getContentId()).isEqualTo("SW-001");
        assertThat(session.getTitle()).isEqualTo("The Mandalorian");
        assertThat(session.getUserId()).isEqualTo("din-djarin");
        assertThat(session.getQuality()).isEqualTo(VideoQuality.UHD_4K);
    }

    @Test
    void shouldIncludeQualityInToString() {
        NetflixSession session = new NetflixSession()
                .withContentId("TEST-001")
                .withTitle("Test")
                .withUserId("tester")
                .withQuality(VideoQuality.SD);

        String result = session.toString();

        assertThat(result).contains("quality=SD");
    }
}
