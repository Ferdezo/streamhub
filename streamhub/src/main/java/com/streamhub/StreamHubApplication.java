package com.streamhub;

import com.streamhub.model.StreamingSession;
import com.streamhub.provider.StreamingProvider;
import com.streamhub.provider.amazon.AmazonPrimeIntegration;
import com.streamhub.provider.amazon.AmazonSession;
import com.streamhub.provider.hbo.HBOMaxIntegration;
import com.streamhub.provider.hbo.HBOSession;
import com.streamhub.provider.netflix.NetflixIntegration;
import com.streamhub.provider.netflix.NetflixSession;
import com.streamhub.provider.netflix.VideoQuality;
import com.streamhub.service.StreamingService;

import java.util.Map;

public class StreamHubApplication {

    public static void main(String[] args) {
        Map<String, StreamingProvider> providers = Map.of(
                "netflix", new NetflixIntegration(),
                "hbo", new HBOMaxIntegration(),
                "amazon", new AmazonPrimeIntegration()
        );

        StreamingService streamingService = new StreamingService(providers);

        // Netflix now requires quality parameter
        StreamingSession witcher = new NetflixSession("WT-001", "Witcher", "lambert", VideoQuality.UHD_4K);
        streamingService.startStreaming("netflix", witcher);

        StreamingSession gameOfThrones = new HBOSession("GOT-001", "Game of Thrones", "a-user-has-no-name");
        streamingService.startStreaming("hbo", gameOfThrones);

        StreamingSession fallout = new AmazonSession("FO-001", "Fallout", "vaultie");
        streamingService.startStreaming("amazon", fallout);
    }
}
