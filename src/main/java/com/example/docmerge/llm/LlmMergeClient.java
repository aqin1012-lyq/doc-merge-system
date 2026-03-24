package com.example.docmerge.llm;

public interface LlmMergeClient {
    String mergeSemanticallySimilar(String existing, String candidate);
}
