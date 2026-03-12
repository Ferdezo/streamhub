package com.streamhub.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class SchemaDiscoveryService {

    private static final String SCHEMA_LOCATION = "classpath:schemas/providers/*.json";
    private final ObjectMapper objectMapper = new ObjectMapper();
    private List<ProviderInfo> cachedProviders;

    public List<ProviderInfo> discoverProviders() {
        if (cachedProviders != null) {
            return cachedProviders;
        }

        List<ProviderInfo> providers = new ArrayList<>();
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

        try {
            Resource[] resources = resolver.getResources(SCHEMA_LOCATION);
            for (Resource resource : resources) {
                parseSchema(resource).ifPresent(providers::add);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to discover provider schemas", e);
        }

        cachedProviders = List.copyOf(providers);
        return cachedProviders;
    }

    private java.util.Optional<ProviderInfo> parseSchema(Resource resource) {
        try (InputStream is = resource.getInputStream()) {
            JsonNode root = objectMapper.readTree(is);

            String providerId = extractProviderId(root);
            if (providerId == null) {
                return java.util.Optional.empty();
            }

            JsonNode metadata = root.get("providerMetadata");
            if (metadata == null) {
                return java.util.Optional.empty();
            }

            String displayName = metadata.has("displayName")
                    ? metadata.get("displayName").asText()
                    : providerId;
            String color = metadata.has("color")
                    ? metadata.get("color").asText()
                    : "#000000";

            return java.util.Optional.of(new ProviderInfo(providerId, displayName, color));
        } catch (IOException e) {
            return java.util.Optional.empty();
        }
    }

    private String extractProviderId(JsonNode root) {
        JsonNode properties = root.get("properties");
        if (properties == null) {
            return null;
        }

        JsonNode providerType = properties.get("providerType");
        if (providerType == null) {
            return null;
        }

        JsonNode defaultValue = providerType.get("default");
        return defaultValue != null ? defaultValue.asText() : null;
    }
}
