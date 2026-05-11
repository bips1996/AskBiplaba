package com.askbiplaba.knowledge.chunk;

import com.askbiplaba.config.OpenAiProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SimpleTextChunker implements TextChunker {

    private final OpenAiProperties props;

    public SimpleTextChunker(OpenAiProperties props) {
        this.props = props;
    }

    @Override
    public List<String> chunk(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String normalized = text.strip();
        int max = Math.max(200, props.getMaxChunkChars());
        int overlap = Math.max(0, Math.min(props.getChunkOverlapChars(), max / 2));

        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(start + max, normalized.length());
            String piece = normalized.substring(start, end).strip();
            if (!piece.isEmpty()) {
                chunks.add(piece);
            }
            if (end >= normalized.length()) {
                break;
            }
            start = Math.max(end - overlap, start + 1);
        }
        return chunks;
    }
}
