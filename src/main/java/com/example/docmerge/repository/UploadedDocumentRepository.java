package com.example.docmerge.repository;

import com.example.docmerge.model.entity.UploadedDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UploadedDocumentRepository extends JpaRepository<UploadedDocument, Long> {
}
