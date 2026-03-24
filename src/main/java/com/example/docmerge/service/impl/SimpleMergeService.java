package com.example.docmerge.service.impl;

import com.example.docmerge.model.dto.CreateTaskRequest;
import com.example.docmerge.model.entity.MergeTask;
import com.example.docmerge.model.entity.UploadedDocument;
import com.example.docmerge.service.DocumentService;
import com.example.docmerge.service.MergeService;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class SimpleMergeService implements MergeService {
    private final AtomicLong idGen = new AtomicLong(1);
    private final Map<Long, MergeTask> tasks = new ConcurrentHashMap<>();
    private final DocumentService documentService;

    public SimpleMergeService(DocumentService documentService) {
        this.documentService = documentService;
    }

    @Override
    public MergeTask createTask(CreateTaskRequest request) {
        MergeTask task = new MergeTask();
        Long id = idGen.getAndIncrement();
        task.setId(id);
        task.setTaskName(request.getTaskName());
        task.setFileIds(request.getFileIds());
        task.setStatus("COMPLETED");
        task.setCreatedAt(LocalDateTime.now());
        task.setResultContent(buildStructuredResult(request.getFileIds()));
        tasks.put(id, task);
        return task;
    }

    private String buildStructuredResult(List<Long> fileIds) {
        StringBuilder all = new StringBuilder();
        for (Long fileId : fileIds) {
            UploadedDocument doc = documentService.findById(fileId);
            if (doc != null && doc.getContent() != null) {
                all.append(doc.getContent()).append("\n");
            }
        }

        String[] paragraphs = all.toString().split("\\r?\\n+");
        LinkedHashSet<String> dedup = new LinkedHashSet<>();
        for (String p : paragraphs) {
            String cleaned = normalize(p);
            if (!cleaned.isBlank()) {
                dedup.add(cleaned);
            }
        }

        List<String> sections = new ArrayList<>(dedup);
        StringBuilder result = new StringBuilder();
        result.append("# 合并文档\n\n");
        result.append("## 一、文档概述\n");
        result.append("本文件由系统自动合并生成，已对重复语义近似的基础内容做初步去重。\n\n");
        result.append("## 二、正文内容\n");
        int index = 1;
        for (String section : sections) {
            result.append(index++).append(". ").append(section).append("\n");
        }
        result.append("\n## 三、附注\n");
        result.append("当前版本为 MVP，语义去重采用规范化文本去重，可继续升级为向量语义去重。\n");
        return result.toString();
    }

    private String normalize(String input) {
        return input == null ? "" : input.trim().replaceAll("\\s+", " ");
    }

    @Override
    public List<MergeTask> findAllTasks() {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public MergeTask findTask(Long id) {
        return tasks.get(id);
    }

    @Override
    public byte[] exportTxt(Long taskId) throws IOException {
        MergeTask task = findTask(taskId);
        if (task == null) {
            throw new IOException("Task not found");
        }
        return task.getResultContent().getBytes(StandardCharsets.UTF_8);
    }
}
