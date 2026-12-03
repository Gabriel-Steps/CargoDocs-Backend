package com.company.cargoDocs.dtos.importProcessDtos.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateImportProcessDto(
        String description,
        @NotBlank(message = "Informe o nome do importador")
        String importerName,
        @NotBlank(message = "Informe o nome do exportador")
        String exporterName,
        @NotBlank(message = "Informe o país de origem")
        String originCountry
) {
}
