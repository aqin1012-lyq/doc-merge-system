package com.example.docmerge.service.impl;

import com.example.docmerge.model.entity.UploadedDocument;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class InMemoryDocumentService implements DocumentService {
    private final AtomicLong idGen = new AtomicLong(1);
    private final Map<Long, UploadedDocument> storage = new ConcurrentHashMap<>();

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @Override
    public UploadedDocument save(MultipartFile file) throws IOException {
        Files.createDirectories(Path.of(uploadDir));
        Long id = idGen.getAndIncrement();
        String originalName = file.getOriginalFilename() == null ? ("file-" + id) : file.getOriginalFilename();
        Path target = Path.of(uploadDir, id + "-" + originalName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        UploadedDocument doc = new UploadedDocument();
        doc.setId(id);
        doc.setFileName(originalName);
        doc.setFileType(extractExt(originalName));
        doc.setStoragePath(target.toString());
        doc.setContent(TextExtractor.extract(file));
        doc.setCreatedAt(LocalDateTime.now());
        storage.put(id, doc);
        return doc;
    }

    @Override
    public List<UploadedDocument> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public UploadedDocument findById(Long id) {
        return storage.get(id);
    }

    private String extractExt(String fileName) {
        int idx = fileName.lastIndexOf('.');
        return idx > -1 ? fileName.substring(idx + 1).toLowerCase() : "unknown";
    }
}
