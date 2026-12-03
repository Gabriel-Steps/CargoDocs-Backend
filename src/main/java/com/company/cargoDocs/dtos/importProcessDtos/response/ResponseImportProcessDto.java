package com.company.cargoDocs.dtos.importProcessDtos.response;

import com.company.cargoDocs.models.enums.ImportProcessStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record ResponseImportProcessDto(
        UUID id,
        String processNumber,
        String description,
        String importerName,
        String exporterName,
        String originCountry,
        ImportProcessStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
