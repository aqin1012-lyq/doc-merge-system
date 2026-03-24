package com.example.docmerge.ollama;

import com.example.docmerge.llm.LlmMergeClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Component
@ConditionalOnProperty(name = "app.ollama.enabled", havingValue = "true", matchIfMissing = true)
public class OllamaLlmMergeClient implements LlmMergeClient {
    private final WebClient webClient;
    private final OllamaProperties properties;

    public OllamaLlmMergeClient(WebClient ollamaWebClient, OllamaProperties properties) {
        this.webClient = ollamaWebClient;
        this.properties = properties;
    }

    @Override
    public String mergeSemanticallySimilar(String existing, String candidate) {
        String prompt = "你是一个企业级文档整理助手。请将下面两段语义重复或高度相似的内容合并为一段：" +
                "\n要求：1. 去掉重复表达；2. 保留全部关键信息；3. 表述准确、简洁、正式；4. 只输出合并后的最终文本，不要解释。" +
                "\n\n段落A：\n" + existing + "\n\n段落B：\n" + candidate;

        OllamaGenerateRequest request = new OllamaGenerateRequest();
        request.setModel(properties.getChatModel());
        request.setPrompt(prompt);
        request.setStream(false);

        OllamaGenerateResponse response = webClient.post()
                .uri("/api/generate")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OllamaGenerateResponse.class)
                .block(Duration.ofSeconds(properties.getTimeoutSeconds()));

        if (response == null || response.getResponse() == null || response.getResponse().isBlank()) {
            return existing.length() >= candidate.length() ? existing : candidate;
        }
        return response.getResponse().trim();
    }
}
