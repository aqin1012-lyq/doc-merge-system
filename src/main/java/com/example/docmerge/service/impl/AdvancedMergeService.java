package com.example.docmerge.service.impl;

import com.example.docmerge.llm.LlmMergeClient;
import com.example.docmerge.model.dto.CreateTaskRequest;
import com.example.docmerge.model.entity.MergeTask;
import com.example.docmerge.model.entity.UploadedDocument;
import com.example.docmerge.repository.MergeTaskRepository;
import com.example.docmerge.semantic.LocalSemanticSimilarityService;
import com.example.docmerge.semantic.SemanticSimilarityService;
import com.example.docmerge.service.DocumentService;
import com.example.docmerge.service.MergeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdvancedMergeService implements MergeService {
    private final DocumentService documentService;
    private final MergeTaskRepository taskRepository;
    private final SemanticSimilarityService semanticSimilarityService;
    private final LlmMergeClient llmMergeClient;
    private final LocalSemanticSimilarityService localSemanticSimilarityService;

    @Value("${app.semantic-threshold:0.78}")
    private double semanticThreshold;

    @Value("${app.semantic.enable-llm-merge:true}")
    private boolean enableLlmMerge;

    public AdvancedMergeService(DocumentService documentService,
                                MergeTaskRepository taskRepository,
                                SemanticSimilarityService semanticSimilarityService,
                                LlmMergeClient llmMergeClient,
                                LocalSemanticSimilarityService localSemanticSimilarityService) {
        this.documentService = documentService;
        this.taskRepository = taskRepository;
        this.semanticSimilarityService = semanticSimilarityService;
        this.llmMergeClient = llmMergeClient;
        this.localSemanticSimilarityService = localSemanticSimilarityService;
    }

    @Override
    public MergeTask createTask(CreateTaskRequest request) {
        MergeTask task = new MergeTask();
        task.setTaskName(request.getTaskName());
        task.setFileIds(request.getFileIds());
        task.setStatus("COMPLETED");
        task.setCreatedAt(LocalDateTime.now());
        task.setResultContent(buildStructuredResult(request.getFileIds()));
        return taskRepository.save(task);
    }

    private String buildStructuredResult(List<Long> fileIds) {
        List<String> semanticParagraphs = new ArrayList<>();
        for (Long fileId : fileIds) {
            UploadedDocument doc = documentService.findById(fileId);
            if (doc == null || doc.getContent() == null) continue;
            String[] paragraphs = doc.getContent().split("\\r?\\n+");
            for (String paragraph : paragraphs) {
                String candidate = normalize(paragraph);
                if (candidate.isBlank()) continue;
                mergeOrAppend(semanticParagraphs, candidate);
            }
        }

        StringBuilder result = new StringBuilder();
        result.append("# 合并文档\n\n");
        result.append("## 一、文档摘要\n");
        result.append("本文件由系统自动合并生成，支持本地模型优先与缺失模型自动降级。\n\n");
        result.append("## 二、核心内容\n");
        for (int i = 0; i < semanticParagraphs.size(); i++) {
            result.append(i + 1).append(". ").append(semanticParagraphs.get(i)).append("\n");
        }
        result.append("\n## 三、说明\n");
        result.append("当前版本支持 embedding / LLM 模式，并在模型缺失或 Ollama 不可达时自动回退到本地语义规则去重。\n");
        return result.toString();
    }

    private void mergeOrAppend(List<String> existing, String candidate) {
        for (int i = 0; i < existing.size(); i++) {
            String current = existing.get(i);
            if (isSemanticallyDuplicate(current, candidate)) {
                String merged = safeMerge(current, candidate);
                existing.set(i, merged);
                return;
            }
        }
        existing.add(candidate);
    }

    private boolean isSemanticallyDuplicate(String a, String b) {
        try {
            return semanticSimilarityService.isSemanticallyDuplicate(a, b, semanticThreshold);
        } catch (Exception e) {
            return localSemanticSimilarityService.isSemanticallyDuplicate(a, b, semanticThreshold);
        }
    }

    private String safeMerge(String a, String b) {
        if (!enableLlmMerge) {
            return preferLonger(a, b);
        }
        try {
            String merged = llmMergeClient.mergeSemanticallySimilar(a, b);
            return (merged == null || merged.isBlank()) ? preferLonger(a, b) : merged;
        } catch (Exception e) {
            return preferLonger(a, b);
        }
    }

    private String preferLonger(String a, String b) {
        return a.length() >= b.length() ? a : b;
    }

    private String normalize(String input) {
        return input == null ? "" : input.trim().replaceAll("\\s+", " ");
    }

    @Override
    public List<MergeTask> findAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    public MergeTask findTask(Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    @Override
    public byte[] exportTxt(Long taskId) throws IOException {
        MergeTask task = findTask(taskId);
        if (task == null) throw new IOException("Task not found");
        return task.getResultContent().getBytes(StandardCharsets.UTF_8);
    }
}
