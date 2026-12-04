package com.company.cargoDocs.controllers;

import com.company.cargoDocs.dtos.ResponseApiDto;
import com.company.cargoDocs.dtos.importProcessDtos.request.CreateImportProcessDto;
import com.company.cargoDocs.dtos.importProcessDtos.request.UpdateImportProcessDto;
import com.company.cargoDocs.dtos.importProcessDtos.request.UpdateImportProcessStatusDto;
import com.company.cargoDocs.dtos.importProcessDtos.response.ResponseImportProcessDto;
import com.company.cargoDocs.dtos.importProcessHistoryDtos.response.ResponseImportProcessHistoryDto;
import com.company.cargoDocs.services.ImportProcessHistoryService;
import com.company.cargoDocs.services.ImportProcessService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/import-process")
public class ImportProcessController {

    private final ImportProcessService importProcessService;
    private final ImportProcessHistoryService importProcessHistoryService;

    public ImportProcessController(
            ImportProcessService importProcessService,
            ImportProcessHistoryService importProcessHistoryService){
        this.importProcessService = importProcessService;
        this.importProcessHistoryService = importProcessHistoryService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseApiDto<Void> create(
            @RequestBody @Valid CreateImportProcessDto dto,
            @AuthenticationPrincipal Jwt jwt
            ){
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        importProcessService.create(dto, userId);

        return new ResponseApiDto<>(true, "Processo de importação criado com sucesso!", null);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseApiDto<ResponseImportProcessDto>> findById(
            @PathVariable UUID id
            ){
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, null, importProcessService.findById(id))
        );
    }

    @GetMapping
    public ResponseEntity<ResponseApiDto<Page<ResponseImportProcessDto>>> findAll(
            Pageable pageable
    ){
        return ResponseEntity.ok(
                new ResponseApiDto<>(true,  null, importProcessService.findAll(pageable))
        );
    }

    @GetMapping("/number/{processNumber}")
    public ResponseEntity<ResponseApiDto<ResponseImportProcessDto>> findByProcessNumber(
            @PathVariable String processNumber
    ){
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, null, importProcessService.findByProcessNumber(processNumber))
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PutMapping("/{id}")
    public ResponseEntity<ResponseApiDto<Void>> update(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateImportProcessDto dto,
            @AuthenticationPrincipal Jwt jwt
            ){
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        importProcessService.update(userId, dto, id);

        return ResponseEntity.ok(new ResponseApiDto<>(true, "Processo atualizado com sucesso", null));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ResponseApiDto<Void>> updateStatus(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateImportProcessStatusDto dto,
            @AuthenticationPrincipal Jwt jwt
    ){
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        importProcessService.updateStatus(dto.status(), id, userId);

        return ResponseEntity.ok(
                new ResponseApiDto<>(true, "Status do processo atualizado com sucesso!", null)
        );
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<ResponseApiDto<Page<ResponseImportProcessHistoryDto>>> findAllHistories(
            @PathVariable UUID id,
            Pageable pageable
    ){
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, null, importProcessHistoryService.findAllByImportProcess(id, pageable))
        );
    }
}
