package com.askbiplaba.knowledge.vector;

import com.askbiplaba.domain.DocumentChunk;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class InMemoryVectorStore implements VectorStore {

    private final List<DocumentChunk> storage = new CopyOnWriteArrayList<>();

    @Override
    public void upsert(java.util.Collection<DocumentChunk> chunks) {
        List<DocumentChunk> toAdd = new ArrayList<>();
        for (DocumentChunk chunk : chunks) {
            toAdd.add(chunk);
        }
        storage.addAll(toAdd);
    }

    @Override
    public void clear() {
        storage.clear();
    }

    @Override
    public List<DocumentChunk> search(float[] queryEmbedding, int topK) {
        if (queryEmbedding == null || queryEmbedding.length == 0) {
            return List.of();
        }

        return storage.stream()
                .map(chunk -> new ScoredChunk(chunk, cosineSimilarity(queryEmbedding, toPrimitive(chunk.getEmbedding()))))
                .sorted(Comparator.comparingDouble(ScoredChunk::score).reversed())
                .limit(topK)
                .map(ScoredChunk::chunk)
                .toList();
    }

    private static float[] toPrimitive(List<Float> list) {
        float[] arr = new float[list.size()];
        for (int i = 0; i < list.size(); i++) {
            arr[i] = list.get(i);
        }
        return arr;
    }

    private static double cosineSimilarity(float[] a, float[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException("Vector dimensions must match");
        }

        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }

        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private record ScoredChunk(DocumentChunk chunk, double score) {
    }
}
