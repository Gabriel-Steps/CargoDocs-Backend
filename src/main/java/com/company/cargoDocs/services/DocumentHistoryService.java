package com.company.cargoDocs.services;

import com.company.cargoDocs.dtos.documentHistoryDtos.request.CreateDocumentHistoryDto;
import com.company.cargoDocs.dtos.documentHistoryDtos.response.ResponseDocumentHistoryDto;
import com.company.cargoDocs.models.DocumentHistory;
import com.company.cargoDocs.repositories.DocumentHistoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class DocumentHistoryService {

    private final DocumentHistoryRepository documentHistoryRepository;

    public DocumentHistoryService(
            DocumentHistoryRepository documentHistoryRepository
    ){
        this.documentHistoryRepository = documentHistoryRepository;
    }

    @Transactional
    public void create(CreateDocumentHistoryDto dto){
        DocumentHistory documentHistory = new DocumentHistory(
                dto.document(),
                dto.user(),
                dto.actionDocument(),
                dto.description()
        );

        documentHistoryRepository.save(documentHistory);
    }

    public Page<ResponseDocumentHistoryDto> findAllByDocument(UUID documentId, Pageable pageable){
        return documentHistoryRepository.findAllByDocumentIdOrderByCreatedAtDesc(documentId, pageable)
                .map(this::toResponse);
    }

    private ResponseDocumentHistoryDto toResponse(DocumentHistory documentHistory){
        return new ResponseDocumentHistoryDto(
                documentHistory.getDocument().getId(),
                documentHistory.getDocument().getName(),
                documentHistory.getUser().getId(),
                documentHistory.getUser().getName(),
                documentHistory.getAction(),
                documentHistory.getCreatedAt()
        );
    }
}
