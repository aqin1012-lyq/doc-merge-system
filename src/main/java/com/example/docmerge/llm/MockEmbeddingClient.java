package com.example.docmerge.llm;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.ollama.enabled", havingValue = "false", matchIfMissing = false)
public class MockEmbeddingClient implements EmbeddingClient {
    @Override
    public double[] embed(String text) {
        String normalized = text == null ? "" : text.trim().toLowerCase();
        double[] vector = new double[16];
        for (int i = 0; i < normalized.length(); i++) {
            vector[i % vector.length] += normalized.charAt(i);
        }
        double norm = 0D;
        for (double v : vector) norm += v * v;
        norm = Math.sqrt(norm);
        if (norm == 0) return vector;
        for (int i = 0; i < vector.length; i++) vector[i] = vector[i] / norm;
        return vector;
    }
}
