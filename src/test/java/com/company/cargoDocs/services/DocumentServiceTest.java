package com.company.cargoDocs.services;

import com.company.cargoDocs.dtos.documentDtos.request.CreateDocumentDto;
import com.company.cargoDocs.exceptions.customExceptions.storageExceptions.ResourceEmptyFileException;
import com.company.cargoDocs.exceptions.customExceptions.storageExceptions.ResourceFileTooLargeException;
import com.company.cargoDocs.exceptions.customExceptions.storageExceptions.ResourceInvalidFileTypeException;
import com.company.cargoDocs.models.Document;
import com.company.cargoDocs.models.ImportProcess;
import com.company.cargoDocs.models.enums.DocumentType;
import com.company.cargoDocs.repositories.DocumentRepository;
import com.company.cargoDocs.repositories.ImportProcessRepository;
import com.company.cargoDocs.services.storage.FileStorageService;
import com.company.cargoDocs.services.storage.LocalFileStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private ImportProcessRepository importProcessRepository;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private MultipartFile file;

    private LocalFileStorageService localFileStorageService;

    @InjectMocks
    private DocumentService documentService;

    @BeforeEach
    void setUp() {
        localFileStorageService = new LocalFileStorageService("./test-storage");
    }

    @Test
    void shouldReturnSameValue() {

        int expected = 10;
        int actual = 10;

        assertEquals(expected, actual);
    }

    @Test
    void shouldThrowException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    throw new IllegalArgumentException("Erro de teste");
                }
        );
    }

    @Test
    void shouldReturnImportProcess() {
        UUID id = UUID.randomUUID();

        ImportProcess importProcess = new ImportProcess(
                "PR-001",
                "Primeiro processo do sistema",
                "Importador",
                "Exportador",
                "Brasil"
        );

        when(importProcessRepository.findById(id))
                .thenReturn(Optional.of(importProcess));

        Optional<ImportProcess> result =
                importProcessRepository.findById(id);

        assertEquals(importProcess, result.orElseThrow());
    }

    @Test
    void shouldDeleteFileWhenDocumentSaveFails() throws IOException {

        UUID processId = UUID.randomUUID();

        ImportProcess importProcess = new ImportProcess(
                "PR-001",
                "Primeiro processo",
                "Importador",
                "Exportador",
                "Brasil"
        );

        CreateDocumentDto dto = new CreateDocumentDto(
                processId,
                "Commercial Invoice",
                "Fatura comercial",
                DocumentType.COMMERCIAL_INVOICE
        );

        when(importProcessRepository.findById(processId))
                .thenReturn(Optional.of(importProcess));

        when(fileStorageService.store(file))
                .thenReturn("arquivo-teste.pdf");

        when(documentRepository.save(any(Document.class)))
                .thenThrow(new RuntimeException("Falha simulada no banco"));

        assertThrows(RuntimeException.class, () ->
                documentService.create(dto, file)
        );

        verify(fileStorageService).delete("arquivo-teste.pdf");
    }

    @Test
    void shouldRejectEmptyFile() throws IOException {

        when(file.isEmpty()).thenReturn(true);

        assertThrows(
                ResourceEmptyFileException.class,
                () -> localFileStorageService.store(file)
        );
    }

    @Test
    void shouldRejectFileLargerThan10MB() throws IOException {

        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(10L * 1024 * 1024 + 1);

        assertThrows(
                ResourceFileTooLargeException.class,
                () -> localFileStorageService.store(file)
        );
    }

    @Test
    void shouldRejectNonPdfFile() throws IOException {

        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(1024L);
        when(file.getContentType()).thenReturn("image/png");

        assertThrows(
                ResourceInvalidFileTypeException.class,
                () -> localFileStorageService.store(file)
        );
    }

    @Test
    void shouldRejectFileWithInvalidPdfSignature() throws IOException {

        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(1024L);
        when(file.getContentType()).thenReturn("application/pdf");
        when(file.getBytes()).thenReturn("conteudo invalido".getBytes());

        assertThrows(
                ResourceInvalidFileTypeException.class,
                () -> localFileStorageService.store(file)
        );
    }
}
