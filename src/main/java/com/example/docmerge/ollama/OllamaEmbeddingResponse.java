package com.example.docmerge.ollama;

import java.util.List;

public class OllamaEmbeddingResponse {
    private List<Double> embeddings;

    public List<Double> getEmbeddings() { return embeddings; }
    public void setEmbeddings(List<Double> embeddings) { this.embeddings = embeddings; }
}
