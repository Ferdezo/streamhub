package com.streamhub.config;

import com.streamhub.provider.DefaultIntegration;
import com.streamhub.provider.StreamingProvider;
import com.streamhub.service.StreamingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.stream.Collectors;

@Configuration
public class StreamingConfig {

    @Bean
    public StreamingService streamingService(SchemaDiscoveryService discoveryService) {
        var providers = discoveryService.discoverProviders()
                .stream()
                .collect(Collectors.toMap(
                        ProviderInfo::id,
                        info -> (StreamingProvider) new DefaultIntegration(info.displayName())
                ));
        return new StreamingService(providers);
    }
}
