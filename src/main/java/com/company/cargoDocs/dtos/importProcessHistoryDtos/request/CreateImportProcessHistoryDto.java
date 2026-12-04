package com.company.cargoDocs.dtos.importProcessHistoryDtos.request;

import com.company.cargoDocs.models.ImportProcess;
import com.company.cargoDocs.models.User;
import com.company.cargoDocs.models.enums.ActionImportProcess;
import jakarta.validation.constraints.NotNull;

public record CreateImportProcessHistoryDto(
        ImportProcess importProcess,
        User user,
        ActionImportProcess action,
        String description
) {
}
