package com.streamhub.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.codemodel.JDefinedClass;
import org.jsonschema2pojo.AbstractAnnotator;

import java.util.Optional;

public class ProviderMetadataAnnotator extends AbstractAnnotator {

    @Override
    public void propertyInclusion(JDefinedClass clazz, JsonNode schema) {
        super.propertyInclusion(clazz, schema);
        Optional.ofNullable(schema.get("providerMetadata"))
                .ifPresent(metadata -> {
                    String displayName = metadata.path("displayName").asText("");
                    String color = metadata.path("color").asText("#000000");

                    clazz.annotate(ProviderMetadata.class)
                            .param("displayName", displayName)
                            .param("color", color);
                });
    }
}
