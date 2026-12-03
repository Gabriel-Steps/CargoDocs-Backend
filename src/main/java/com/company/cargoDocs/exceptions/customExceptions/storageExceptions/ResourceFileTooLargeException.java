package com.company.cargoDocs.exceptions.customExceptions.storageExceptions;

public class ResourceFileTooLargeException extends RuntimeException {
    public ResourceFileTooLargeException(String message) {
        super(message);
    }
}
