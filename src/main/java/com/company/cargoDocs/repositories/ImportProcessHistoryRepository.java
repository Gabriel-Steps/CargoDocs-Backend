package com.company.cargoDocs.repositories;

import com.company.cargoDocs.models.ImportProcessHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ImportProcessHistoryRepository extends JpaRepository<ImportProcessHistory, UUID> {
    Page<ImportProcessHistory> findAllByImportProcessIdOrderByCreatedAtDesc(UUID importProcessId, Pageable pageable);
}
