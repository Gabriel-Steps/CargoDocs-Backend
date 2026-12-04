package com.company.cargoDocs.services;

import com.company.cargoDocs.dtos.importProcessHistoryDtos.request.CreateImportProcessHistoryDto;
import com.company.cargoDocs.dtos.importProcessHistoryDtos.response.ResponseImportProcessHistoryDto;
import com.company.cargoDocs.exceptions.customExceptions.ResourceNotFoundException;
import com.company.cargoDocs.models.ImportProcess;
import com.company.cargoDocs.models.ImportProcessHistory;
import com.company.cargoDocs.models.User;
import com.company.cargoDocs.repositories.ImportProcessHistoryRepository;
import com.company.cargoDocs.repositories.ImportProcessRepository;
import com.company.cargoDocs.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ImportProcessHistoryService {

    private final ImportProcessHistoryRepository importProcessHistoryRepository;

    public ImportProcessHistoryService(
            ImportProcessHistoryRepository importProcessHistoryRepository){
        this.importProcessHistoryRepository = importProcessHistoryRepository;
    }

    @Transactional
    public void create(CreateImportProcessHistoryDto dto){
        ImportProcessHistory importProcessHistory = new ImportProcessHistory(
                dto.importProcess(),
                dto.user(),
                dto.action(),
                dto.description()
        );

        importProcessHistoryRepository.save(importProcessHistory);
    }

    public Page<ResponseImportProcessHistoryDto> findAllByImportProcess(UUID id, Pageable pageable){
        return importProcessHistoryRepository.findAllByImportProcessIdOrderByCreatedAtDesc(id, pageable)
                .map(this::toResponse);
    }

    private ResponseImportProcessHistoryDto toResponse(ImportProcessHistory importProcessHistory){
        return new ResponseImportProcessHistoryDto(
                importProcessHistory.getId(),
                importProcessHistory.getImportProcess().getId(),
                importProcessHistory.getImportProcess().getProcessNumber(),
                importProcessHistory.getUser().getId(),
                importProcessHistory.getUser().getName(),
                importProcessHistory.getAction(),
                importProcessHistory.getCreatedAt()
        );
    }
}
