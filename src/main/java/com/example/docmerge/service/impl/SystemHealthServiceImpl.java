package com.example.docmerge.service.impl;

import com.example.docmerge.model.vo.SystemHealthVO;
import com.example.docmerge.ollama.OllamaProperties;
import com.example.docmerge.ollama.OllamaTagInfo;
import com.example.docmerge.ollama.OllamaTagsResponse;
import com.example.docmerge.service.SystemHealthService;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

@Service
public class SystemHealthServiceImpl implements SystemHealthService {
    private final WebClient webClient;
    private final OllamaProperties properties;

    public SystemHealthServiceImpl(WebClient ollamaWebClient, OllamaProperties properties) {
        this.webClient = ollamaWebClient;
        this.properties = properties;
    }

    @Override
    public SystemHealthVO check() {
        SystemHealthVO vo = new SystemHealthVO();
        vo.setOllamaBaseUrl(properties.getBaseUrl());
        vo.setEmbeddingModel(properties.getEmbeddingModel());
        vo.setChatModel(properties.getChatModel());
        vo.setFallbackToLocalEnabled(true);

        try {
            OllamaTagsResponse response = webClient.get()
                    .uri("/api/tags")
                    .retrieve()
                    .bodyToMono(OllamaTagsResponse.class)
                    .block(Duration.ofSeconds(Math.min(properties.getTimeoutSeconds(), 15)));

            vo.setOllamaReachable(true);
            Set<String> modelNames = new HashSet<>();
            if (response != null && response.getModels() != null) {
                for (OllamaTagInfo model : response.getModels()) {
                    if (model.getName() != null) modelNames.add(model.getName());
                }
            }

            vo.setEmbeddingModelReady(modelNames.contains(properties.getEmbeddingModel()));
            vo.setChatModelReady(modelNames.contains(properties.getChatModel()));
            vo.setLlmMergeDegraded(!vo.isChatModelReady());

            if (vo.isEmbeddingModelReady() && vo.isChatModelReady()) {
                vo.setMessage("Ollama 服务正常，所需模型已就绪。当前使用 embedding + LLM 融合模式。");
            } else if (vo.isEmbeddingModelReady()) {
                vo.setMessage("Embedding 模型可用，但聊天模型缺失：系统将继续进行语义去重，并降级为不使用 LLM 融合。");
            } else {
                vo.setMessage("Embedding 模型缺失：系统将降级为本地语义规则去重。请检查 ollama list。");
            }
        } catch (Exception e) {
            vo.setOllamaReachable(false);
            vo.setEmbeddingModelReady(false);
            vo.setChatModelReady(false);
            vo.setFallbackToLocalEnabled(true);
            vo.setLlmMergeDegraded(true);
            vo.setMessage("无法连接本地 Ollama：系统将降级为本地语义规则去重。错误信息：" + e.getMessage());
        }

        return vo;
    }
}
