package com.askbiplaba.repository;

import com.askbiplaba.model.Document;
import com.askbiplaba.model.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, UUID> {

    List<DocumentChunk> findByDocument(Document document);

    List<DocumentChunk> findByDocumentId(UUID documentId);

    List<DocumentChunk> findByContentContainingIgnoreCase(String content);

    long countByDocument(Document document);
}
