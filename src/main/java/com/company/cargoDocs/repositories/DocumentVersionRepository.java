package com.company.cargoDocs.repositories;

import com.company.cargoDocs.models.DocumentVersion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DocumentVersionRepository extends JpaRepository<DocumentVersion, UUID> {
    Page<DocumentVersion> findAllByDocumentIdOrderByVersionNumberAsc(UUID documentId, Pageable pageable);
    Optional<DocumentVersion> findTopByDocumentIdOrderByVersionNumberDesc(UUID documentId);
}
