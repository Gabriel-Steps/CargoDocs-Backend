package com.company.cargoDocs.services;

import com.company.cargoDocs.dtos.importProcessDtos.request.CreateImportProcessDto;
import com.company.cargoDocs.dtos.importProcessDtos.request.UpdateImportProcessDto;
import com.company.cargoDocs.dtos.importProcessDtos.response.ResponseImportProcessDto;
import com.company.cargoDocs.dtos.importProcessHistoryDtos.request.CreateImportProcessHistoryDto;
import com.company.cargoDocs.exceptions.customExceptions.ResourceAlreadyExistsException;
import com.company.cargoDocs.exceptions.customExceptions.InvalidStatusException;
import com.company.cargoDocs.exceptions.customExceptions.ResourceNotFoundException;
import com.company.cargoDocs.models.ImportProcess;
import com.company.cargoDocs.models.User;
import com.company.cargoDocs.models.enums.ActionImportProcess;
import com.company.cargoDocs.models.enums.ImportProcessStatus;
import com.company.cargoDocs.repositories.ImportProcessRepository;
import com.company.cargoDocs.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ImportProcessService {

    private final ImportProcessRepository importProcessRepository;
    private final UserRepository userRepository;
    private final ImportProcessHistoryService importProcessHistoryService;

    public ImportProcessService(
            ImportProcessRepository importProcessRepository,
            UserRepository userRepository,
            ImportProcessHistoryService importProcessHistoryService){
        this.importProcessRepository = importProcessRepository;
        this.userRepository = userRepository;
        this.importProcessHistoryService = importProcessHistoryService;
    }

    @Transactional
    public void create(CreateImportProcessDto dto, UUID userId){
        if(importProcessRepository.existsByProcessNumber(dto.processNumber()))
            throw new ResourceAlreadyExistsException(
                    "Esse número de processo já existe dentro do sistema: " + dto.processNumber()
            );

        ImportProcess importProcess = new ImportProcess(
                dto.processNumber(),
                dto.description(),
                dto.importerName(),
                dto.exporterName(),
                dto.originCountry()
        );

        importProcessRepository.save(importProcess);

        handleSaveHistory(
                importProcess,
                userId,
                ActionImportProcess.CREATE,
                "Usuário criou o processo de importação"
        );
    }

    public ResponseImportProcessDto findById(UUID id){
        ImportProcess importProcess = importProcessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum processo de importação encontrado com esse identificador: " + id
                ));

        return toResponse(importProcess);
    }

    public ResponseImportProcessDto findByProcessNumber(String processNumber){
        ImportProcess importProcess = importProcessRepository.findByProcessNumber(processNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum processo de importação encontrado com esse número: " + processNumber
                ));

        return toResponse(importProcess);
    }

    public Page<ResponseImportProcessDto> findAll(Pageable pageable){
        return importProcessRepository.findAll(pageable)
                .map(this::toResponse);
    }

    @Transactional
    public void update(UUID userId, UpdateImportProcessDto dto, UUID id){
        ImportProcess importProcess = importProcessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum processo de importação encontrado com esse identificador: " + id
                ));

        importProcess.onUpdate(dto);
        importProcessRepository.save(importProcess);

        handleSaveHistory(
                importProcess,
                userId,
                ActionImportProcess.UPDATE,
                "Usuário atualizou informações do processo de importação"
        );
    }

    @Transactional
    public void updateStatus(String status, UUID id, UUID userId){

        ImportProcessStatus newStatus;

        try {
            newStatus = ImportProcessStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new InvalidStatusException("Status informado é inválido: " + status);
        }

        ImportProcess importProcess = importProcessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum processo de importação encontrado com esse identificador: " + id
                ));

        importProcess.updateStatus(newStatus);
        importProcessRepository.save(importProcess);

        handleSaveHistory(
                importProcess,
                userId,
                ActionImportProcess.UPDATE_STATUS,
                "Usuário atualizou o status do processo de importação"
        );
    }

    private ResponseImportProcessDto toResponse(ImportProcess entity) {
        return new ResponseImportProcessDto(
                entity.getId(),
                entity.getProcessNumber(),
                entity.getDescription(),
                entity.getImporterName(),
                entity.getExporterName(),
                entity.getOriginCountry(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private void handleSaveHistory(ImportProcess importProcess, UUID userId, ActionImportProcess action, String description){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum usuário encontrado com esse identificador " + userId
                ));

        CreateImportProcessHistoryDto createImportProcessHistoryDto = new
                CreateImportProcessHistoryDto(
                importProcess,
                user,
                action,
                description
        );

        importProcessHistoryService.create(createImportProcessHistoryDto);
    }
}
