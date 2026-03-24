package com.example.docmerge.controller;

import com.example.docmerge.common.ApiResponse;
import com.example.docmerge.model.entity.UploadedDocument;
import com.example.docmerge.service.DocumentService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload")
    public ApiResponse<List<UploadedDocument>> upload(@RequestParam("files") MultipartFile[] files) throws IOException {
        List<UploadedDocument> result = new ArrayList<>();
        for (MultipartFile file : files) {
            result.add(documentService.save(file));
        }
        return ApiResponse.ok(result);
    }

    @GetMapping
    public ApiResponse<List<UploadedDocument>> list() {
        return ApiResponse.ok(documentService.findAll());
    }
}
