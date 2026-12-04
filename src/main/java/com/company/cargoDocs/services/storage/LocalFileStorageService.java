package com.company.cargoDocs.services.storage;

import com.company.cargoDocs.exceptions.customExceptions.ResourceNotFoundException;
import com.company.cargoDocs.exceptions.customExceptions.storageExceptions.ResourceEmptyFileException;
import com.company.cargoDocs.exceptions.customExceptions.storageExceptions.ResourceFileTooLargeException;
import com.company.cargoDocs.exceptions.customExceptions.storageExceptions.ResourceInvalidFileTypeException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;

@Service
public class LocalFileStorageService implements FileStorageService{

    private final Path storagePath;
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final byte[] PDF_SIGNATURE = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    public LocalFileStorageService(
            @Value("${app.storage.location}") String storageLocation
    ) {
        this.storagePath = Paths.get(storageLocation);
        try{
            Files.createDirectories(storagePath);
        }catch (IOException e){
            throw new IllegalStateException(
                    "Não foi possível inicializar o diretório de armazenamento.",
                    e
            );
        }
    }

    @Override
    public String store(MultipartFile file) throws IOException {
        if(file.isEmpty())
            throw new ResourceEmptyFileException(
                    "O arquivo enviado está vazio."
            );

        if(file.getSize() > MAX_FILE_SIZE)
            throw new ResourceFileTooLargeException(
                    "O arquivo é muito grande, deve ter no máximo 10MB"
            );

        if(!Objects.equals(file.getContentType(), "application/pdf"))
            throw new ResourceInvalidFileTypeException(
                    "Só é permitido arquivos .pdf"
            );

        if(!isPdf(file.getBytes()))
            throw new ResourceInvalidFileTypeException(
                    "Só é permitido arquivos .pdf"
            );

        String storedFileName = UUID.randomUUID() + ".pdf";
        Path destination = storagePath.resolve(storedFileName);

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, destination);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível armazenar o arquivo.", e);
        }

        return storedFileName;
    }

    @Override
    public void delete(String storedFilename) throws IOException {
        Path destination = storagePath.resolve(storedFilename);
        Files.deleteIfExists(destination);
    }

    @Override
    public Resource load(String storedFileName) throws MalformedURLException {
        Path filePath = storagePath.resolve(storedFileName);

        Resource resource = new UrlResource(filePath.toUri());

        if(!resource.exists() || !resource.isReadable()) {
            throw new ResourceNotFoundException(
                    "Arquivo não encontrado no armazenamento."
            );
        }

        return resource;
    }

    private boolean isPdf(byte[] fileBytes) {
        if(fileBytes.length >= 5){
            return Arrays.equals(
                    fileBytes, 0, 5,
                    PDF_SIGNATURE, 0, 5
            );
        }
        return false;
    }
}
