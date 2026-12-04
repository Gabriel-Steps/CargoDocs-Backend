package com.company.cargoDocs.services.storage;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.net.MalformedURLException;

public interface FileStorageService {
    String store(MultipartFile file) throws IOException;
    void delete(String storedFilename) throws IOException;
    Resource load(String storedFileName) throws MalformedURLException;
}
