package com.company.cargoDocs.services;

import com.company.cargoDocs.dtos.documentDtos.request.CreateDocumentDto;
import com.company.cargoDocs.dtos.documentDtos.response.ResponseDocumentDto;
import com.company.cargoDocs.dtos.documentHistoryDtos.request.CreateDocumentHistoryDto;
import com.company.cargoDocs.dtos.documentVersionDtos.response.ResponseDocumentVersionDto;
import com.company.cargoDocs.exceptions.customExceptions.ResourceNotFoundException;
import com.company.cargoDocs.models.Document;
import com.company.cargoDocs.models.DocumentVersion;
import com.company.cargoDocs.models.ImportProcess;
import com.company.cargoDocs.models.User;
import com.company.cargoDocs.models.enums.ActionDocument;
import com.company.cargoDocs.repositories.DocumentRepository;
import com.company.cargoDocs.repositories.DocumentVersionRepository;
import com.company.cargoDocs.repositories.ImportProcessRepository;
import com.company.cargoDocs.repositories.UserRepository;
import com.company.cargoDocs.services.storage.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ImportProcessRepository importProcessRepository;
    private final FileStorageService fileStorageService;
    private  final DocumentVersionRepository documentVersionRepository;
    private final UserRepository userRepository;
    private final DocumentHistoryService documentHistoryService;

    public DocumentService(
            DocumentRepository documentRepository,
            ImportProcessRepository importProcessRepository,
            FileStorageService fileStorageService,
            DocumentVersionRepository documentVersionRepository,
            UserRepository userRepository,
            DocumentHistoryService documentHistoryService){
        this.documentRepository = documentRepository;
        this.importProcessRepository = importProcessRepository;
        this.fileStorageService = fileStorageService;
        this.documentVersionRepository = documentVersionRepository;
        this.userRepository = userRepository;
        this.documentHistoryService = documentHistoryService;
    }

    @Transactional
    public ResponseDocumentDto create(CreateDocumentDto dto, MultipartFile file, UUID userId) throws IOException {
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

            DocumentVersion documentVersion = new DocumentVersion(
                    newDocument,
                    1,
                    storedFileName,
                    storedFileName
            );

            documentVersionRepository.save(documentVersion);

            handleSaveHistory(document, userId, ActionDocument.CREATED, "Usuário criou um novo documento para o processo");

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

    public Page<ResponseDocumentDto> findAllByImportProcess(UUID id, Pageable pageable){

        if (!importProcessRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Nenhum processo de importação encontrado com o identificador " + id
            );
        }

        return documentRepository.findAllByImportProcessId(id, pageable)
                .map(this::toResponse);
    }

    public Resource download(UUID id, UUID userId) throws MalformedURLException {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum documento encontrado com o identificador " + id
                ));

        handleSaveHistory(document, userId, ActionDocument.DOWNLOADED, "Usuário realizou o download desse arquivo");

        return fileStorageService.load(document.getFilePath());
    }

    public Resource downloadByDocumentVersionId(UUID documentVersionId) throws MalformedURLException{
        DocumentVersion documentVersion = documentVersionRepository.findById(documentVersionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhuma versão desse documennto foi encontrada com esse identificador: " + documentVersionId
                ));

        return fileStorageService.load(documentVersion.getFilePath());
    }

    public Page<ResponseDocumentVersionDto> findVersions(UUID documentId, Pageable pageable){
        if(!documentRepository.existsById(documentId))
            throw new ResourceNotFoundException(
                    "Nenhum documento encontrado com esse identificador " + documentId
            );

        return documentVersionRepository.findAllByDocumentIdOrderByVersionNumberAsc(documentId, pageable)
                .map(this::toResponseDocumentVersion);
    }

    @Transactional
    public ResponseDocumentDto updateFile(UUID documentId, MultipartFile file, UUID userId) throws IOException {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum documento foi encontrado com esse identificador " + documentId
                ));

        DocumentVersion latestVersion = documentVersionRepository.findTopByDocumentIdOrderByVersionNumberDesc(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Não foi encontrado nenhuma versão anterior do documento com esse identificador " + documentId
                ));

        String storedFileName = fileStorageService.store(file);

        try{
            Integer nextVersionNumber = latestVersion.getVersionNumber() + 1;

            DocumentVersion newDocumentVersion = new DocumentVersion(
                    document,
                    nextVersionNumber,
                    storedFileName,
                    storedFileName
            );

            documentVersionRepository.save(newDocumentVersion);

            document.updateFile(storedFileName);

            documentRepository.save(document);

            handleSaveHistory(document, userId, ActionDocument.FILE_REPLACED, "Usuário atuazizou o documento.");

            return toResponse(document);
        }catch (RuntimeException e) {
            try {
                fileStorageService.delete(storedFileName);
            } catch (Exception deleteException) {
                e.addSuppressed(deleteException);
            }
            throw e;
        }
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

    private ResponseDocumentVersionDto toResponseDocumentVersion(DocumentVersion documentVersion){
        return new ResponseDocumentVersionDto(
                documentVersion.getId(),
                documentVersion.getDocument().getId(),
                documentVersion.getDocument().getName(),
                documentVersion.getVersionNumber(),
                documentVersion.getFileName(),
                documentVersion.getCreatedAt()
        );
    }

    private void handleSaveHistory(Document document, UUID userId, ActionDocument actionDocument, String description){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum usuário encontrado com o identificador " + userId
                ));

        CreateDocumentHistoryDto createDocumentHistoryDto = new CreateDocumentHistoryDto(
                document,
                user,
                actionDocument,
                description
        );

        documentHistoryService.create(createDocumentHistoryDto);
    }
}
