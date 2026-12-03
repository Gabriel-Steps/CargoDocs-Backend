package com.company.cargoDocs.dtos.importProcessDtos.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateImportProcessStatusDto(
        @NotBlank(message = "Informe o novo valor do status")
        String status
) {
}
