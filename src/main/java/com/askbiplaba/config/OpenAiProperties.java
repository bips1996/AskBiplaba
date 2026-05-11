package com.askbiplaba.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "openai")
public class OpenAiProperties {

    private String apiKey = "";
    private String baseUrl = "https://api.openai.com/v1";
    private String embeddingModel = "text-embedding-3-small";
    private String chatModel = "gpt-4.1-mini";
    private int maxChunkChars = 1000;
    private int chunkOverlapChars = 120;
    private int retrievalTopK = 5;
    private int embeddingBatchSize = 8;
    private int embeddingMaxCharsPerInput = 24000;
    private int embeddingMinDelayBetweenBatchesMs = 200;
    private int embeddingMaxRetries = 8;
    private int embeddingRetryBaseDelayMs = 800;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getEmbeddingModel() {
        return embeddingModel;
    }

    public void setEmbeddingModel(String embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public String getChatModel() {
        return chatModel;
    }

    public void setChatModel(String chatModel) {
        this.chatModel = chatModel;
    }

    public int getMaxChunkChars() {
        return maxChunkChars;
    }

    public void setMaxChunkChars(int maxChunkChars) {
        this.maxChunkChars = maxChunkChars;
    }

    public int getChunkOverlapChars() {
        return chunkOverlapChars;
    }

    public void setChunkOverlapChars(int chunkOverlapChars) {
        this.chunkOverlapChars = chunkOverlapChars;
    }

    public int getRetrievalTopK() {
        return retrievalTopK;
    }

    public void setRetrievalTopK(int retrievalTopK) {
        this.retrievalTopK = retrievalTopK;
    }

    public int getEmbeddingBatchSize() {
        return embeddingBatchSize;
    }

    public void setEmbeddingBatchSize(int embeddingBatchSize) {
        this.embeddingBatchSize = embeddingBatchSize;
    }

    public int getEmbeddingMinDelayBetweenBatchesMs() {
        return embeddingMinDelayBetweenBatchesMs;
    }

    public void setEmbeddingMinDelayBetweenBatchesMs(int embeddingMinDelayBetweenBatchesMs) {
        this.embeddingMinDelayBetweenBatchesMs = embeddingMinDelayBetweenBatchesMs;
    }

    public int getEmbeddingMaxRetries() {
        return embeddingMaxRetries;
    }

    public void setEmbeddingMaxRetries(int embeddingMaxRetries) {
        this.embeddingMaxRetries = embeddingMaxRetries;
    }

    public int getEmbeddingRetryBaseDelayMs() {
        return embeddingRetryBaseDelayMs;
    }

    public void setEmbeddingRetryBaseDelayMs(int embeddingRetryBaseDelayMs) {
        this.embeddingRetryBaseDelayMs = embeddingRetryBaseDelayMs;
    }

    public int getEmbeddingMaxCharsPerInput() {
        return embeddingMaxCharsPerInput;
    }

    public void setEmbeddingMaxCharsPerInput(int embeddingMaxCharsPerInput) {
        this.embeddingMaxCharsPerInput = embeddingMaxCharsPerInput;
    }
}
