package com.streamhub.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.streamhub.model.StreamingSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.Primary;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.stereotype.Component;

@Component
@Primary
public class PolymorphicSessionObjectMapper extends ObjectMapper {

    private static final Logger log = LoggerFactory.getLogger(PolymorphicSessionObjectMapper.class);
    private static final String BASE_PACKAGE = "com.streamhub";

    public PolymorphicSessionObjectMapper() {
        super();
        log.info("Initializing PolymorphicSessionObjectMapper...");
        setSerializationInclusion(JsonInclude.Include.NON_NULL);
        configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        addMixIn(StreamingSession.class, StreamingSessionTypeInfo.class);
        log.info("Added mixin for StreamingSession with providerType discriminator");
        registerSessionSubtypes();
        log.info("PolymorphicSessionObjectMapper initialization complete");
    }

    private void registerSessionSubtypes() {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AssignableTypeFilter(StreamingSession.class));

        var components = scanner.findCandidateComponents(BASE_PACKAGE);
        log.info("Found {} StreamingSession implementations in package {}", components.size(), BASE_PACKAGE);

        components.stream()
                .map(BeanDefinition::getBeanClassName)
                .forEach(this::registerSessionType);
    }

    private void registerSessionType(String className) {
        try {
            @SuppressWarnings("unchecked")
            var sessionClass = (Class<? extends StreamingSession>) Class.forName(className);
            var instance = sessionClass.getDeclaredConstructor().newInstance();
            String providerType = instance.getProviderType();
            registerSubtypes(new NamedType(sessionClass, providerType));
            log.info("Registered subtype: {} -> {}", providerType, className);
        } catch (ReflectiveOperationException e) {
            log.error("Failed to register session type: {}", className, e);
            throw new IllegalStateException("Failed to register session type: " + className, e);
        }
    }

    @JsonTypeInfo(
            use = JsonTypeInfo.Id.NAME,
            include = JsonTypeInfo.As.EXISTING_PROPERTY,
            property = "providerType"
    )
    private abstract static class StreamingSessionTypeInfo {}
}
