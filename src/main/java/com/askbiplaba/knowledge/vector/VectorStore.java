package com.askbiplaba.knowledge.vector;

import com.askbiplaba.domain.DocumentChunk;

import java.util.Collection;
import java.util.List;

public interface VectorStore {

    void upsert(Collection<DocumentChunk> chunks);

    List<DocumentChunk> search(float[] queryEmbedding, int topK);

    void clear();
}
