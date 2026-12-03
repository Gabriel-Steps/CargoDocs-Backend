package com.company.cargoDocs.controllers;

import com.company.cargoDocs.dtos.ResponseApiDto;
import com.company.cargoDocs.dtos.importProcessDtos.request.CreateImportProcessDto;
import com.company.cargoDocs.dtos.importProcessDtos.request.UpdateImportProcessDto;
import com.company.cargoDocs.dtos.importProcessDtos.request.UpdateImportProcessStatusDto;
import com.company.cargoDocs.dtos.importProcessDtos.response.ResponseImportProcessDto;
import com.company.cargoDocs.services.ImportProcessService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/import-process")
public class ImportProcessController {

    private final ImportProcessService importProcessService;

    public ImportProcessController(ImportProcessService importProcessService){
        this.importProcessService = importProcessService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseApiDto<Void> create(
            @RequestBody @Valid CreateImportProcessDto dto
            ){
        importProcessService.create(dto);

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

    @PutMapping("/{id}")
    public ResponseEntity<ResponseApiDto<Void>> update(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateImportProcessDto dto
            ){
        importProcessService.update(dto, id);

        return ResponseEntity.ok(new ResponseApiDto<>(true, "Processo atualizado com sucesso", null));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ResponseApiDto<Void>> updateStatus(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateImportProcessStatusDto dto
    ){
        importProcessService.updateStatus(dto.status(), id);

        return ResponseEntity.ok(
                new ResponseApiDto<>(true, "Status do processo atualizado com sucesso!", null)
        );
    }
}
