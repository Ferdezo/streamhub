package com.streamhub.provider.netflix;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class VideoQualityTest {

    @Test
    void shouldHaveFourQualityLevels() {
        assertThat(VideoQuality.values()).hasSize(4);
    }

    @Test
    void shouldContainExpectedValues() {
        assertThat(VideoQuality.values())
                .containsExactly(
                        VideoQuality.SD,
                        VideoQuality.HD,
                        VideoQuality.FULL_HD,
                        VideoQuality.UHD_4K
                );
    }

    @ParameterizedTest
    @CsvSource({
            "SD, SD",
            "HD, HD",
            "FULL_HD, FULL_HD",
            "UHD_4K, UHD_4K"
    })
    void shouldParseFromString(String input, VideoQuality expected) {
        VideoQuality quality = VideoQuality.valueOf(input);

        assertThat(quality).isEqualTo(expected);
    }
}
