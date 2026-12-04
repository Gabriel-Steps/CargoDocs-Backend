package com.company.cargoDocs.dtos.documentVersionDtos.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record ResponseDocumentVersionDto(
        UUID id,
        UUID documentId,
        String documentName,
        Integer versionNumber,
        String fileName,
        LocalDateTime createdAt
) {
}
