package com.askbiplaba.service;

import com.askbiplaba.application.port.ChatPort;
import com.askbiplaba.application.port.EmbeddingPort;
import com.askbiplaba.config.OpenAiProperties;
import com.askbiplaba.domain.DocumentChunk;
import com.askbiplaba.knowledge.vector.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AskBiplabaService {

    private static final String SYSTEM_PROMPT = """
            You are AskBiplaba, a helpful assistant that speaks on behalf of Biplaba based only on the \
            CONTEXT provided below. If the answer is not in the context, say you do not have that \
            information in the indexed materials. Be concise and professional.
            """;

    private final VectorStore vectorStore;
    private final EmbeddingPort embeddingPort;
    private final ChatPort chatPort;
    private final OpenAiProperties props;

    public AskBiplabaService(VectorStore vectorStore,
                             EmbeddingPort embeddingPort,
                             ChatPort chatPort,
                             OpenAiProperties props) {
        this.vectorStore = vectorStore;
        this.embeddingPort = embeddingPort;
        this.chatPort = chatPort;
        this.props = props;
    }

    public String answerQuestion(String question) {
        if (question == null || question.isBlank()) {
            return "Please ask a non-empty question.";
        }
        float[] qVec = embeddingPort.embedTexts(List.of(question)).get(0);
        int k = Math.max(1, props.getRetrievalTopK());
        List<DocumentChunk> hits = vectorStore.search(qVec, k);
        if (hits.isEmpty()) {
            return "No indexed content yet. Use POST /api/data/refresh/all?reindex=true (or refresh per source), then POST /admin/reindex so content under datasync.directory (default external-data/) is embedded.";
        }
        String context = hits.stream()
                .map(c -> "[" + c.getSourceType() + " " + c.getSourceId() + "]\n" + c.getContent())
                .collect(Collectors.joining("\n\n---\n\n"));

        String userMessage = """
                CONTEXT:
                %s

                QUESTION:
                %s
                """.formatted(context, question.strip());

        return chatPort.chat(SYSTEM_PROMPT, userMessage);
    }
}
