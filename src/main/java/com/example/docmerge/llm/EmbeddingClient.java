package com.example.docmerge.llm;

public interface EmbeddingClient {
    double[] embed(String text);
}
