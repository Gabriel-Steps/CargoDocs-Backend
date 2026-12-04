package com.company.cargoDocs.dtos.documentHistoryDtos.response;

import com.company.cargoDocs.models.enums.ActionDocument;

import java.time.LocalDateTime;
import java.util.UUID;

public record ResponseDocumentHistoryDto(
        UUID documentId,
        String documentName,
        UUID userId,
        String nameUser,
        ActionDocument actionDocument,
        LocalDateTime createdAt
) {
}
