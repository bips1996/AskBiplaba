package com.askbiplaba.domain;

import java.util.List;
import java.util.UUID;

public class DocumentChunk {

    private final UUID id;
    private final SourceType sourceType;
    private final String sourceId;
    private final String content;
    private final List<Float> embedding;

    public DocumentChunk(UUID id,
                         SourceType sourceType,
                         String sourceId,
                         String content,
                         List<Float> embedding) {
        this.id = id;
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.content = content;
        this.embedding = embedding;
    }

    public UUID getId() {
        return id;
    }

    public SourceType getSourceType() {
        return sourceType;
    }

    public String getSourceId() {
        return sourceId;
    }

    public String getContent() {
        return content;
    }

    public List<Float> getEmbedding() {
        return embedding;
    }
}
