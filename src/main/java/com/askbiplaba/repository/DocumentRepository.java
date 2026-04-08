package com.askbiplaba.repository;

import com.askbiplaba.model.Document;
import com.askbiplaba.model.DocumentSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    List<Document> findBySource(DocumentSource source);

    List<Document> findByTitleContainingIgnoreCase(String title);
}
