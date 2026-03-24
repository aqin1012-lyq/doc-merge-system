package com.example.docmerge.semantic;

public interface SemanticSimilarityService {
    double similarity(String a, String b);
    boolean isSemanticallyDuplicate(String a, String b, double threshold);
}
