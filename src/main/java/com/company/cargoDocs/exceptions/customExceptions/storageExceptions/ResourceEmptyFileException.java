package com.company.cargoDocs.exceptions.customExceptions.storageExceptions;

public class ResourceEmptyFileException extends RuntimeException {
    public ResourceEmptyFileException(String message) {
        super(message);
    }
}
