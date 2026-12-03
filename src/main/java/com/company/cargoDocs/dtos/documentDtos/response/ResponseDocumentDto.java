package com.company.cargoDocs.dtos.documentDtos.response;

import com.company.cargoDocs.models.enums.DocumentType;

import java.time.LocalDateTime;
import java.util.UUID;

public record ResponseDocumentDto(
        UUID id,
        UUID importProcessId,
        String processNumber,
        String name,
        String description,
        DocumentType documentType,
        String fileName,
        LocalDateTime createdAt
) {
}
