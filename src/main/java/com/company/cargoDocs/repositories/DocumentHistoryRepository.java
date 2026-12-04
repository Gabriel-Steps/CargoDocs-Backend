package com.company.cargoDocs.repositories;

import com.company.cargoDocs.models.DocumentHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DocumentHistoryRepository extends JpaRepository<DocumentHistory, UUID> {
    Page<DocumentHistory> findAllByDocumentIdOrderByCreatedAtDesc(UUID documentId, Pageable pageable);
}
