package com.streamhub.web;

import com.streamhub.model.StreamingSession;
import com.streamhub.provider.amazon.AmazonSession;
import com.streamhub.provider.hbo.HBOSession;
import com.streamhub.provider.netflix.NetflixSession;
import com.streamhub.provider.netflix.VideoQuality;
import com.streamhub.service.StreamingService;
import com.streamhub.web.dto.ContentDto;
import com.streamhub.web.dto.PlayRequest;
import com.streamhub.web.dto.PlayResponse;
import com.streamhub.web.dto.ProviderDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class StreamingController {

    private final StreamingService streamingService;

    public StreamingController(StreamingService streamingService) {
        this.streamingService = streamingService;
    }

    @GetMapping("/providers")
    public List<ProviderDto> getProviders() {
        return List.of(
                new ProviderDto("netflix", "Netflix", "#E50914"),
                new ProviderDto("hbo", "HBO Max", "#5822B4"),
                new ProviderDto("amazon", "Amazon Prime", "#00A8E1")
        );
    }

    @GetMapping("/catalog")
    public List<ContentDto> getCatalog() {
        return List.of(
                new ContentDto("WT-001", "The Witcher", "netflix"),
                new ContentDto("PL-001", "1670", "netflix"),
                new ContentDto("GOT-001", "Game of Thrones", "hbo"),
                new ContentDto("KT-001", "Knight of the Seven Kingdoms", "hbo"),
                new ContentDto("FO-001", "Fallout", "amazon"),
                new ContentDto("LOTR-001", "Lord of the Rings", "amazon")
        );
    }

    @PostMapping("/play")
    public ResponseEntity<PlayResponse> play(@RequestBody PlayRequest request) {
        StreamingSession session = createProviderSession(request);
        String sessionId = streamingService.startStreaming(request.provider(), session);

        String quality = request.provider().equals("netflix") ? request.quality() : null;

        return ResponseEntity.ok(new PlayResponse(
                sessionId,
                request.provider(),
                request.title(),
                "playing",
                quality
        ));
    }

    private StreamingSession createProviderSession(PlayRequest request) {
        return switch (request.provider()) {
            case "netflix" -> new NetflixSession(
                    request.contentId(),
                    request.title(),
                    request.userId(),
                    parseQuality(request.quality())  // Netflix-specific: must pass quality
            );
            case "hbo" -> new HBOSession(
                    request.contentId(),
                    request.title(),
                    request.userId()
            );
            case "amazon" -> new AmazonSession(
                    request.contentId(),
                    request.title(),
                    request.userId()
            );
            default -> throw new IllegalArgumentException("Unknown provider: " + request.provider());
        };
    }

    private VideoQuality parseQuality(String quality) {
        if (quality == null || quality.isBlank()) {
            return VideoQuality.HD;
        }
        return VideoQuality.valueOf(quality);
    }
}
