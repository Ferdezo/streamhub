package com.streamhub.web;

import com.streamhub.config.SchemaDiscoveryService;
import com.streamhub.model.StreamingSession;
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
    private final SchemaDiscoveryService schemaDiscoveryService;

    public StreamingController(StreamingService streamingService,
                               SchemaDiscoveryService schemaDiscoveryService) {
        this.streamingService = streamingService;
        this.schemaDiscoveryService = schemaDiscoveryService;
    }

    @GetMapping("/providers")
    public List<ProviderDto> getProviders() {
        return schemaDiscoveryService.discoverProviders()
                .stream()
                .map(info -> new ProviderDto(info.id(), info.displayName(), info.color()))
                .toList();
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
        StreamingSession session = request.session();
        String sessionId = streamingService.startStreaming(session.getProviderType(), session);
        return ResponseEntity.ok(new PlayResponse(sessionId, "playing", session));
    }
}
