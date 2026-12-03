package com.company.cargoDocs.dtos.documentDtos.request;

import com.company.cargoDocs.models.enums.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public record CreateDocumentDto(
        @NotNull UUID importProcessId,
        @NotBlank(message = "Informe o nome do documento")
        String name,
        String description,
        @NotNull DocumentType documentType
        ) {
}
