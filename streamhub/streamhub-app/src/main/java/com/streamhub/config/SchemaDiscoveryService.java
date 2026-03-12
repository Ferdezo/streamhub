package com.streamhub.config;

import com.streamhub.model.StreamingSession;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Optional;

@Service
public class SchemaDiscoveryService {

    private static final String BASE_PACKAGE = "com.streamhub";
    private List<ProviderInfo> cachedProviders;

    public List<ProviderInfo> discoverProviders() {
        if (cachedProviders != null) {
            return cachedProviders;
        }

        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AssignableTypeFilter(StreamingSession.class));

        cachedProviders = scanner.findCandidateComponents(BASE_PACKAGE)
                .stream()
                .map(this::toProviderInfo)
                .flatMap(Optional::stream)
                .toList();

        return cachedProviders;
    }

    private Optional<ProviderInfo> toProviderInfo(BeanDefinition beanDefinition) {
        try {
            Class<?> clazz = Class.forName(beanDefinition.getBeanClassName());
            ProviderMetadata metadata = clazz.getAnnotation(ProviderMetadata.class);
            if (metadata == null) {
                return Optional.empty();
            }

            StreamingSession instance = (StreamingSession) clazz.getDeclaredConstructor().newInstance();
            var providerInfo = new ProviderInfo(instance.getProviderType(), metadata.displayName(), metadata.color());

            return Optional.of(providerInfo);
        } catch (ClassNotFoundException | NoSuchMethodException | InstantiationException |
                 IllegalAccessException | InvocationTargetException e) {
            return Optional.empty();
        }
    }
}
