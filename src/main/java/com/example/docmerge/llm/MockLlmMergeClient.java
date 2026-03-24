package com.example.docmerge.llm;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.ollama.enabled", havingValue = "false", matchIfMissing = false)
public class MockLlmMergeClient implements LlmMergeClient {
    @Override
    public String mergeSemanticallySimilar(String existing, String candidate) {
        if (existing == null || existing.isBlank()) return candidate;
        if (candidate == null || candidate.isBlank()) return existing;
        return existing.length() >= candidate.length() ? existing : candidate;
    }
}
