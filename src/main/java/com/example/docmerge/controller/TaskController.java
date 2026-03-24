package com.example.docmerge.controller;

import com.example.docmerge.common.ApiResponse;
import com.example.docmerge.model.dto.CreateTaskRequest;
import com.example.docmerge.model.entity.MergeTask;
import com.example.docmerge.service.ExportService;
import com.example.docmerge.service.MergeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final MergeService mergeService;
    private final ExportService exportService;

    public TaskController(MergeService mergeService, ExportService exportService) {
        this.mergeService = mergeService;
        this.exportService = exportService;
    }

    @PostMapping
    public ApiResponse<MergeTask> create(@Valid @RequestBody CreateTaskRequest request) throws IOException {
        return ApiResponse.ok(mergeService.createTask(request));
    }

    @GetMapping
    public ApiResponse<List<MergeTask>> list() {
        return ApiResponse.ok(mergeService.findAllTasks());
    }

    @GetMapping("/{id}")
    public ApiResponse<MergeTask> detail(@PathVariable Long id) {
        return ApiResponse.ok(mergeService.findTask(id));
    }

    @GetMapping("/{id}/export/txt")
    public ResponseEntity<byte[]> exportTxt(@PathVariable Long id) throws IOException {
        byte[] bytes = mergeService.exportTxt(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=merge-task-" + id + ".txt")
                .contentType(MediaType.TEXT_PLAIN)
                .body(bytes);
    }

    @GetMapping("/{id}/export/word")
    public ResponseEntity<byte[]> exportWord(@PathVariable Long id) throws IOException {
        MergeTask task = mergeService.findTask(id);
        byte[] bytes = exportService.exportWord(task.getTaskName(), task.getResultContent());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=merge-task-" + id + ".docx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(bytes);
    }

    @GetMapping("/{id}/export/pdf")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long id) throws IOException {
        MergeTask task = mergeService.findTask(id);
        byte[] bytes = exportService.exportPdf(task.getTaskName(), task.getResultContent());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=merge-task-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }
}
