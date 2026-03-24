package com.example.docmerge.semantic;

import com.example.docmerge.llm.EmbeddingClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.semantic.mode", havingValue = "embedding")
public class EmbeddingSemanticSimilarityService implements SemanticSimilarityService {
    private final EmbeddingClient embeddingClient;

    public EmbeddingSemanticSimilarityService(EmbeddingClient embeddingClient) {
        this.embeddingClient = embeddingClient;
    }

    @Override
    public double similarity(String a, String b) {
        double[] va = embeddingClient.embed(a);
        double[] vb = embeddingClient.embed(b);
        return cosine(va, vb);
    }

    @Override
    public boolean isSemanticallyDuplicate(String a, String b, double threshold) {
        return similarity(a, b) >= threshold;
    }

    private double cosine(double[] a, double[] b) {
        if (a == null || b == null || a.length != b.length || a.length == 0) return 0D;
        double dot = 0D;
        double na = 0D;
        double nb = 0D;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        if (na == 0D || nb == 0D) return 0D;
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }
}
