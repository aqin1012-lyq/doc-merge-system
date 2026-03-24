package com.example.docmerge.model.vo;

public class SystemHealthVO {
    private boolean ollamaReachable;
    private boolean embeddingModelReady;
    private boolean chatModelReady;
    private boolean fallbackToLocalEnabled;
    private boolean llmMergeDegraded;
    private String ollamaBaseUrl;
    private String embeddingModel;
    private String chatModel;
    private String message;

    public boolean isOllamaReachable() { return ollamaReachable; }
    public void setOllamaReachable(boolean ollamaReachable) { this.ollamaReachable = ollamaReachable; }
    public boolean isEmbeddingModelReady() { return embeddingModelReady; }
    public void setEmbeddingModelReady(boolean embeddingModelReady) { this.embeddingModelReady = embeddingModelReady; }
    public boolean isChatModelReady() { return chatModelReady; }
    public void setChatModelReady(boolean chatModelReady) { this.chatModelReady = chatModelReady; }
    public boolean isFallbackToLocalEnabled() { return fallbackToLocalEnabled; }
    public void setFallbackToLocalEnabled(boolean fallbackToLocalEnabled) { this.fallbackToLocalEnabled = fallbackToLocalEnabled; }
    public boolean isLlmMergeDegraded() { return llmMergeDegraded; }
    public void setLlmMergeDegraded(boolean llmMergeDegraded) { this.llmMergeDegraded = llmMergeDegraded; }
    public String getOllamaBaseUrl() { return ollamaBaseUrl; }
    public void setOllamaBaseUrl(String ollamaBaseUrl) { this.ollamaBaseUrl = ollamaBaseUrl; }
    public String getEmbeddingModel() { return embeddingModel; }
    public void setEmbeddingModel(String embeddingModel) { this.embeddingModel = embeddingModel; }
    public String getChatModel() { return chatModel; }
    public void setChatModel(String chatModel) { this.chatModel = chatModel; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
