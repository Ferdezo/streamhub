package com.streamhub;

import java.util.Map;

import com.streamhub.provider.amazon.AmazonSession;
import com.streamhub.provider.hbo.HBOSession;
import com.streamhub.provider.netflix.NetflixSession;
import com.streamhub.model.StreamingSession;
import com.streamhub.provider.StreamingProvider;
import com.streamhub.provider.amazon.AmazonPrimeIntegration;
import com.streamhub.provider.hbo.HBOMaxIntegration;
import com.streamhub.provider.netflix.NetflixIntegration;
import com.streamhub.service.StreamingService;

public class StreamHubApplication {

    public static void main(String[] args) {
        Map<String, StreamingProvider> providers = Map.of(
                "netflix", new NetflixIntegration(),
                "hbo", new HBOMaxIntegration(),
                "amazon", new AmazonPrimeIntegration()
        );

        StreamingService streamingService = new StreamingService(providers);

        StreamingSession witcher = new NetflixSession()
                .withProviderType("netflix")
                .withContentId("WT-001")
                .withTitle("Witcher")
                .withUserId("lambert");
        streamingService.startStreaming(witcher.getProviderType(), witcher);

        StreamingSession gameOfThrones = new HBOSession()
                .withProviderType("hbo")
                .withContentId("GOT-001")
                .withTitle("Game of Thrones")
                .withUserId("a-user-has-no-name");
        streamingService.startStreaming(gameOfThrones.getProviderType(), gameOfThrones);

        StreamingSession fallout = new AmazonSession()
                .withProviderType("amazon")
                .withContentId("FO-001")
                .withTitle("Fallout")
                .withUserId("vaultie");
        streamingService.startStreaming(fallout.getProviderType(), fallout);
    }
}
