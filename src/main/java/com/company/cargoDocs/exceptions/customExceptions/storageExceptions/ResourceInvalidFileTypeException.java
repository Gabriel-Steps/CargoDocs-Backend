package com.company.cargoDocs.exceptions.customExceptions.storageExceptions;

public class ResourceInvalidFileTypeException extends RuntimeException {
    public ResourceInvalidFileTypeException(String message) {
        super(message);
    }
}
