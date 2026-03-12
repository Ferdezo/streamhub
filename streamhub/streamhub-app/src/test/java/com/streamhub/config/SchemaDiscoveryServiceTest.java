package com.streamhub.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SchemaDiscoveryServiceTest {

    private SchemaDiscoveryService schemaDiscoveryService;

    @BeforeEach
    void setUp() {
        schemaDiscoveryService = new SchemaDiscoveryService();
    }

    @Test
    void shouldDiscoverAllProviders() {
        List<ProviderInfo> providers = schemaDiscoveryService.discoverProviders();

        assertThat(providers)
                .extracting(ProviderInfo::id)
                .containsExactlyInAnyOrder("netflix", "hbo", "amazon");
    }

    @Test
    void shouldDiscoverNetflixProviderWithCorrectMetadata() {
        List<ProviderInfo> providers = schemaDiscoveryService.discoverProviders();

        ProviderInfo netflix = providers.stream()
                .filter(p -> p.id().equals("netflix"))
                .findFirst()
                .orElseThrow();

        assertThat(netflix.displayName()).isEqualTo("Netflix");
        assertThat(netflix.color()).isEqualTo("#E50914");
    }

    @Test
    void shouldDiscoverHBOProviderWithCorrectMetadata() {
        List<ProviderInfo> providers = schemaDiscoveryService.discoverProviders();

        ProviderInfo hbo = providers.stream()
                .filter(p -> p.id().equals("hbo"))
                .findFirst()
                .orElseThrow();

        assertThat(hbo.displayName()).isEqualTo("HBO Max");
        assertThat(hbo.color()).isEqualTo("#5822B4");
    }

    @Test
    void shouldDiscoverAmazonProviderWithCorrectMetadata() {
        List<ProviderInfo> providers = schemaDiscoveryService.discoverProviders();

        ProviderInfo amazon = providers.stream()
                .filter(p -> p.id().equals("amazon"))
                .findFirst()
                .orElseThrow();

        assertThat(amazon.displayName()).isEqualTo("Amazon Prime");
        assertThat(amazon.color()).isEqualTo("#00A8E1");
    }

    @Test
    void shouldCacheDiscoveredProviders() {
        List<ProviderInfo> firstCall = schemaDiscoveryService.discoverProviders();
        List<ProviderInfo> secondCall = schemaDiscoveryService.discoverProviders();

        assertThat(firstCall).isSameAs(secondCall);
    }
}
