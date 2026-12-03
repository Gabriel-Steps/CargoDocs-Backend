package com.company.cargoDocs.repositories;

import com.company.cargoDocs.models.ImportProcess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ImportProcessRepository extends JpaRepository<ImportProcess, UUID> {
    boolean existsByProcessNumber(String processNumber);
    Optional<ImportProcess> findByProcessNumber(String processNumber);
}
