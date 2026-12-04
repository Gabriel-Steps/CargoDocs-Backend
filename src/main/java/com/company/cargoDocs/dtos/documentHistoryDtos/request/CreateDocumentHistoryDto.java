package com.company.cargoDocs.dtos.documentHistoryDtos.request;

import com.company.cargoDocs.models.Document;
import com.company.cargoDocs.models.User;
import com.company.cargoDocs.models.enums.ActionDocument;

public record CreateDocumentHistoryDto(
    Document document,
    User user,
    ActionDocument actionDocument,
    String description
) {
}
