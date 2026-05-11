package com.askbiplaba.web;

import com.askbiplaba.service.IngestionService;
import com.askbiplaba.web.dto.ReindexResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {

    private final IngestionService ingestionService;

    public AdminController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/admin/reindex")
    public ReindexResponse reindex() {
        IngestionService.IngestionResult r = ingestionService.reindexAll();
        return new ReindexResponse(
                r.filesProcessed(),
                r.chunksStored(),
                "Reindex complete. Chunks are now searchable via /api/chat."
        );
    }
}
