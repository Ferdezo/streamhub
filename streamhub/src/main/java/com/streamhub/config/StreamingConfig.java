package com.streamhub.config;

import com.streamhub.provider.StreamingProvider;
import com.streamhub.provider.amazon.AmazonPrimeIntegration;
import com.streamhub.provider.hbo.HBOMaxIntegration;
import com.streamhub.provider.netflix.NetflixIntegration;
import com.streamhub.service.StreamingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class StreamingConfig {

    @Bean
    public StreamingService streamingService() {
        Map<String, StreamingProvider> providers = Map.of(
                "netflix", new NetflixIntegration(),
                "hbo", new HBOMaxIntegration(),
                "amazon", new AmazonPrimeIntegration()
        );
        return new StreamingService(providers);
    }
}
