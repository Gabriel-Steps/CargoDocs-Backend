package com.company.cargoDocs.controllers;

import com.company.cargoDocs.dtos.ResponseApiDto;
import com.company.cargoDocs.dtos.documentDtos.request.CreateDocumentDto;
import com.company.cargoDocs.dtos.documentDtos.response.ResponseDocumentDto;
import com.company.cargoDocs.dtos.documentHistoryDtos.response.ResponseDocumentHistoryDto;
import com.company.cargoDocs.dtos.documentVersionDtos.response.ResponseDocumentVersionDto;
import com.company.cargoDocs.models.DocumentVersion;
import com.company.cargoDocs.services.DocumentHistoryService;
import com.company.cargoDocs.services.DocumentService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentHistoryService documentHistoryService;

    public DocumentController(
            DocumentService documentService,
            DocumentHistoryService documentHistoryService){
        this.documentService = documentService;
        this.documentHistoryService = documentHistoryService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseApiDto<ResponseDocumentDto> create(
            @RequestPart("data") @Valid CreateDocumentDto dto,
            @RequestPart("file")MultipartFile file,
            @AuthenticationPrincipal Jwt jwt
            ) throws IOException {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return new ResponseApiDto<>(
                true,
                "Documento criado com sucesso!",
                documentService.create(dto, file, userId)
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
                new ResponseApiDto<>(true, null, documentService.findAllByImportProcess(importProcessId, pageable))
        );
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt)
            throws MalformedURLException {

        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        Resource resource = documentService.download(id, userId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\""
                )
                .body(resource);
    }

    @GetMapping("/version/{documentVersionId}/download")
    public ResponseEntity<Resource> downloadDocumentVersion(@PathVariable UUID documentVersionId)
            throws MalformedURLException {

        Resource resource = documentService.downloadByDocumentVersionId(documentVersionId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\""
                )
                .body(resource);
    }

    @GetMapping("/{documentId}/versions")
    public ResponseEntity<ResponseApiDto<Page<ResponseDocumentVersionDto>>> findAllVersionsByDocument(
            @PathVariable UUID documentId,
            Pageable pageable
    ){
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, null, documentService.findVersions(documentId, pageable))
        );
    }

    @PutMapping(path = "/{documentId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseApiDto<ResponseDocumentDto>> update(
        @PathVariable UUID documentId,
        @RequestPart("file") MultipartFile file,
        @AuthenticationPrincipal Jwt jwt
    ) throws IOException {
        UUID userId = UUID.fromString(jwt.getClaim("userId"));
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, "Documento atualizado com sucesso!", documentService.updateFile(documentId, file, userId))
        );
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<ResponseApiDto<Page<ResponseDocumentHistoryDto>>> findAllHistory(
            @PathVariable UUID id,
            Pageable pageable
    ){
        return ResponseEntity.ok(
                new ResponseApiDto<>(true, null, documentHistoryService.findAllByDocument(id, pageable))
        );
    }
}
