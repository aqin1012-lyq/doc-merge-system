package com.example.docmerge.service;

import com.example.docmerge.model.entity.UploadedDocument;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface DocumentService {
    UploadedDocument save(MultipartFile file) throws IOException;
    List<UploadedDocument> findAll();
    UploadedDocument findById(Long id);
}
