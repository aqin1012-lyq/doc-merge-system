package com.example.docmerge.service.impl;

import com.example.docmerge.model.entity.UploadedDocument;
import com.example.docmerge.repository.UploadedDocumentRepository;
import com.example.docmerge.service.DocumentService;
import com.example.docmerge.util.TextExtractor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DatabaseDocumentService implements DocumentService {
    private final UploadedDocumentRepository repository;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    public DatabaseDocumentService(UploadedDocumentRepository repository) {
        this.repository = repository;
    }

    @Override
    public UploadedDocument save(MultipartFile file) throws IOException {
        Files.createDirectories(Path.of(uploadDir));
        String originalName = file.getOriginalFilename() == null ? "unnamed" : file.getOriginalFilename();
        Path target = Path.of(uploadDir, System.currentTimeMillis() + "-" + originalName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        UploadedDocument doc = new UploadedDocument();
        doc.setFileName(originalName);
        doc.setFileType(extractExt(originalName));
        doc.setStoragePath(target.toString());
        doc.setContent(TextExtractor.extract(file));
        doc.setCreatedAt(LocalDateTime.now());
        return repository.save(doc);
    }

    @Override
    public List<UploadedDocument> findAll() {
        return repository.findAll();
    }

    @Override
    public UploadedDocument findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    private String extractExt(String fileName) {
        int idx = fileName.lastIndexOf('.');
        return idx > -1 ? fileName.substring(idx + 1).toLowerCase() : "unknown";
    }
}
