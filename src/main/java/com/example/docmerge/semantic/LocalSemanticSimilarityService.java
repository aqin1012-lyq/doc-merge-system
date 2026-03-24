package com.example.docmerge.semantic;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@ConditionalOnProperty(name = "app.semantic.mode", havingValue = "local", matchIfMissing = true)
public class LocalSemanticSimilarityService implements SemanticSimilarityService {
    @Override
    public double similarity(String a, String b) {
        if (a == null || b == null) return 0D;
        String x = normalize(a);
        String y = normalize(b);
        if (x.isBlank() || y.isBlank()) return 0D;
        if (x.equals(y)) return 1D;

        Set<String> tokensA = tokenize(x);
        Set<String> tokensB = tokenize(y);
        double tokenScore = jaccard(tokensA, tokensB);
        double charScore = charBigramJaccard(x, y);
        double containBoost = containmentBoost(x, y);

        return Math.min(1D, tokenScore * 0.45 + charScore * 0.45 + containBoost * 0.10);
    }

    @Override
    public boolean isSemanticallyDuplicate(String a, String b, double threshold) {
        return similarity(a, b) >= threshold;
    }

    private String normalize(String text) {
        return text.toLowerCase()
                .replaceAll("[\\t\\r\\n]+", " ")
                .replaceAll("[（）()【】\\[\\]<>《》\"'`]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private Set<String> tokenize(String text) {
        Set<String> set = new LinkedHashSet<>();
        for (String token : text.split("[，。,；;：:、\\s]+")) {
            if (!token.isBlank() && token.length() > 1) set.add(token);
        }
        if (set.isEmpty()) {
            for (int i = 0; i < text.length(); i++) set.add(String.valueOf(text.charAt(i)));
        }
        return set;
    }

    private double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0D;
        Set<String> inter = new HashSet<>(a);
        inter.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return union.isEmpty() ? 0D : (double) inter.size() / union.size();
    }

    private double charBigramJaccard(String a, String b) {
        return jaccard(bigrams(a), bigrams(b));
    }

    private Set<String> bigrams(String text) {
        Set<String> grams = new LinkedHashSet<>();
        if (text.length() < 2) {
            grams.add(text);
            return grams;
        }
        for (int i = 0; i < text.length() - 1; i++) {
            grams.add(text.substring(i, i + 2));
        }
        return grams;
    }

    private double containmentBoost(String a, String b) {
        return (a.contains(b) || b.contains(a)) ? 1D : 0D;
    }
}
