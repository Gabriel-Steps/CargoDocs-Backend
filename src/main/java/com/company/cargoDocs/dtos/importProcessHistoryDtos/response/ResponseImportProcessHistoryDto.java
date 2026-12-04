package com.company.cargoDocs.dtos.importProcessHistoryDtos.response;

import com.company.cargoDocs.models.enums.ActionImportProcess;

import java.time.LocalDateTime;
import java.util.UUID;

public record ResponseImportProcessHistoryDto(
        UUID id,
        UUID importProcessId,
        String processNumber,
        UUID userId,
        String userName,
        ActionImportProcess action,
        LocalDateTime createdAt
) {
}
