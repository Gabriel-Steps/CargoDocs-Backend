package com.company.cargoDocs.controllers;

import com.company.cargoDocs.dtos.ResponseApiDto;
import com.company.cargoDocs.dtos.documentDtos.request.CreateDocumentDto;
import com.company.cargoDocs.dtos.documentDtos.response.ResponseDocumentDto;
import com.company.cargoDocs.services.DocumentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService){
        this.documentService = documentService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseApiDto<ResponseDocumentDto> create(
            @RequestPart("data") @Valid CreateDocumentDto dto,
            @RequestPart("file")MultipartFile file
            ) throws IOException {
        return new ResponseApiDto<>(
                true,
                "Documento criado com sucesso!",
                documentService.create(dto, file)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseApiDto<ResponseDocumentDto>> findById(
            @PathVariable UUID id
            ){
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, null, documentService.findById(id))
        );
    }

    @GetMapping("/import-process/{importProcessId}")
    public ResponseEntity<ResponseApiDto<Page<ResponseDocumentDto>>> findByImportProcess(
            @PathVariable UUID importProcessId,
            Pageable pageable
    ){
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, null, documentService.findAlByImportProcess(importProcessId, pageable))
        );
    }
}
