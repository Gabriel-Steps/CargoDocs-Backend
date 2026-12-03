package com.company.cargoDocs.repositories;

import com.company.cargoDocs.models.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {
    Page<Document> findAllByImportProcessId(UUID importProcessId, Pageable pageable);
}
