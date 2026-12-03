package com.company.cargoDocs.services;

import com.company.cargoDocs.dtos.documentDtos.request.CreateDocumentDto;
import com.company.cargoDocs.dtos.documentDtos.response.ResponseDocumentDto;
import com.company.cargoDocs.exceptions.customExceptions.ResourceNotFoundException;
import com.company.cargoDocs.models.Document;
import com.company.cargoDocs.models.ImportProcess;
import com.company.cargoDocs.repositories.DocumentRepository;
import com.company.cargoDocs.repositories.ImportProcessRepository;
import com.company.cargoDocs.services.storage.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ImportProcessRepository importProcessRepository;
    private final FileStorageService fileStorageService;

    public DocumentService(
            DocumentRepository documentRepository,
            ImportProcessRepository importProcessRepository,
            FileStorageService fileStorageService){
        this.documentRepository = documentRepository;
        this.importProcessRepository = importProcessRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public ResponseDocumentDto create(CreateDocumentDto dto, MultipartFile file) throws IOException {
        ImportProcess importProcess = importProcessRepository.findById(dto.importProcessId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum processo de importação encontrado com o identificador " + dto.importProcessId()
                ));

        String storedFileName = fileStorageService.store(file);

        try{

            Document document = new Document(
                    importProcess,
                    dto.name(),
                    dto.description(),
                    dto.documentType(),
                    storedFileName,
                    storedFileName
            );

            Document newDocument = documentRepository.save(document);

            return toResponse(newDocument);

        }catch (RuntimeException e) {
            try {
                fileStorageService.delete(storedFileName);
            } catch (Exception deleteException) {
                e.addSuppressed(deleteException);
            }
            throw e;
        }
    }

    public ResponseDocumentDto findById(UUID id){
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum documento encontrado com o identificador " + id
                ));

        return toResponse(document);
    }

    public Page<ResponseDocumentDto> findAlByImportProcess(UUID id, Pageable pageable){

        if (!importProcessRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Nenhum processo de importação encontrado com o identificador " + id
            );
        }

        return documentRepository.findAllByImportProcessId(id, pageable)
                .map(this::toResponse);
    }

    private ResponseDocumentDto toResponse(Document document){
        return new ResponseDocumentDto(
                document.getId(),
                document.getImportProcess().getId(),
                document.getImportProcess().getProcessNumber(),
                document.getName(),
                document.getDescription(),
                document.getDocumentType(),
                document.getFileName(),
                document.getCreatedAt()
        );
    }
}
