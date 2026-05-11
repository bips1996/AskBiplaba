package com.askbiplaba.service;

import com.askbiplaba.application.port.EmbeddingPort;
import com.askbiplaba.config.DataSyncProperties;
import com.askbiplaba.domain.DocumentChunk;
import com.askbiplaba.domain.SourceType;
import com.askbiplaba.knowledge.chunk.TextChunker;
import com.askbiplaba.knowledge.vector.VectorStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private final VectorStore vectorStore;
    private final TextChunker chunker;
    private final EmbeddingPort embeddingPort;
    private final DataSyncProperties dataSyncProperties;

    public IngestionService(VectorStore vectorStore,
                            TextChunker chunker,
                            EmbeddingPort embeddingPort,
                            DataSyncProperties dataSyncProperties) {
        this.vectorStore = vectorStore;
        this.chunker = chunker;
        this.embeddingPort = embeddingPort;
        this.dataSyncProperties = dataSyncProperties;
    }

    public IngestionResult reindexAll() {
        vectorStore.clear();
        List<DocumentChunk> allChunks = new ArrayList<>();
        int filesRead = ingestSyncedDirectory(allChunks);
        vectorStore.upsert(allChunks);
        log.info("Ingestion complete: {} files, {} chunks", filesRead, allChunks.size());
        return new IngestionResult(filesRead, allChunks.size());
    }

    private int ingestSyncedDirectory(List<DocumentChunk> allChunks) {
        Path dir = Path.of(dataSyncProperties.getDirectory()).toAbsolutePath().normalize();
        if (!Files.isDirectory(dir)) {
            log.warn("Knowledge directory does not exist yet: {} — run refresh APIs first.", dir);
            return 0;
        }
        int n = 0;
        try (Stream<Path> paths = Files.list(dir)) {
            for (Path p : paths.toList()) {
                if (!Files.isRegularFile(p)) {
                    continue;
                }
                String name = p.getFileName().toString().toLowerCase();
                if (!name.endsWith(".md") && !name.endsWith(".txt")) {
                    continue;
                }
                try {
                    String text = Files.readString(p, StandardCharsets.UTF_8);
                    String sourcePrefix = "sync:" + dir + "/";
                    allChunks.addAll(ingestRaw(p.getFileName().toString(), text, sourcePrefix));
                    n++;
                } catch (java.io.IOException e) {
                    throw new UncheckedIOException("Failed to read " + p, e);
                }
            }
        } catch (java.io.IOException e) {
            throw new UncheckedIOException("Failed to list " + dir, e);
        }
        return n;
    }

    private List<DocumentChunk> ingestRaw(String filename, String text, String sourceIdPrefix) {
        SourceType type = inferSourceType(filename);
        String sourceId = sourceIdPrefix + filename;

        List<String> texts = chunker.chunk(text);
        if (texts.isEmpty()) {
            return List.of();
        }
        List<float[]> vectors = embeddingPort.embedTexts(texts);
        if (vectors.size() != texts.size()) {
            throw new IllegalStateException("Embedding count mismatch for " + filename);
        }

        List<DocumentChunk> out = new ArrayList<>();
        for (int i = 0; i < texts.size(); i++) {
            float[] v = vectors.get(i);
            List<Float> emb = new ArrayList<>(v.length);
            for (float f : v) {
                emb.add(f);
            }
            out.add(new DocumentChunk(UUID.randomUUID(), type, sourceId + "#" + i, texts.get(i), emb));
        }
        return out;
    }

    static SourceType inferSourceType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.contains("resume")) {
            return SourceType.RESUME;
        }
        if (lower.contains("portfolio")) {
            return SourceType.PORTFOLIO;
        }
        if (lower.contains("github")) {
            return SourceType.GITHUB;
        }
        return SourceType.PORTFOLIO;
    }

    public record IngestionResult(int filesProcessed, int chunksStored) {
    }
}
