package com.askbiplaba.web;

import com.askbiplaba.service.DataSyncService;
import com.askbiplaba.service.IngestionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/data")
public class DataSyncController {

    private final DataSyncService dataSyncService;
    private final IngestionService ingestionService;

    public DataSyncController(DataSyncService dataSyncService, IngestionService ingestionService) {
        this.dataSyncService = dataSyncService;
        this.ingestionService = ingestionService;
    }

    @PostMapping("/refresh/resume")
    public Map<String, Object> refreshResume(@RequestParam(defaultValue = "false") boolean reindex) {
        var r = dataSyncService.refreshResume();
        return withOptionalReindex(reindex, Map.of(
                "resume", Map.of("filename", r.filename(), "path", r.absolutePath())
        ));
    }

    @PostMapping("/refresh/github")
    public Map<String, Object> refreshGitHub(@RequestParam(defaultValue = "false") boolean reindex) {
        var r = dataSyncService.refreshGitHub();
        return withOptionalReindex(reindex, Map.of(
                "github", Map.of("filename", r.filename(), "path", r.absolutePath())
        ));
    }

    @PostMapping("/refresh/portfolio")
    public Map<String, Object> refreshPortfolio(@RequestParam(defaultValue = "false") boolean reindex) {
        var r = dataSyncService.refreshPortfolio();
        return withOptionalReindex(reindex, Map.of(
                "portfolio", Map.of("filename", r.filename(), "path", r.absolutePath())
        ));
    }

    @PostMapping("/refresh/all")
    public Map<String, Object> refreshAll(@RequestParam(defaultValue = "true") boolean reindex) {
        var sync = dataSyncService.refreshAll();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("directory", sync.directory());
        body.put("filesWritten", sync.filesWritten());
        if (reindex) {
            IngestionService.IngestionResult ing = ingestionService.reindexAll();
            body.put("reindexed", true);
            body.put("ingestion", Map.of(
                    "filesProcessed", ing.filesProcessed(),
                    "chunksStored", ing.chunksStored()
            ));
        } else {
            body.put("reindexed", false);
        }
        return body;
    }

    private Map<String, Object> withOptionalReindex(boolean reindex, Map<String, ?> refreshed) {
        Map<String, Object> body = new LinkedHashMap<>(refreshed);
        body.put("knowledgeDirectory", dataSyncService.knowledgeDir().toString());
        if (reindex) {
            IngestionService.IngestionResult ing = ingestionService.reindexAll();
            body.put("reindexed", true);
            body.put("ingestion", Map.of(
                    "filesProcessed", ing.filesProcessed(),
                    "chunksStored", ing.chunksStored()
            ));
        } else {
            body.put("reindexed", false);
        }
        return body;
    }
}
