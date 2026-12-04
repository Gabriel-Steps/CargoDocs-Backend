package com.company.cargoDocs.exceptions.customExceptions.authExceptions;

public class ResourceInactiveUserLoginNotAllowedException extends RuntimeException {
    public ResourceInactiveUserLoginNotAllowedException(String message) {
        super(message);
    }
}
