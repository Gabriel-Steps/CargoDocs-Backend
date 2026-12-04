package com.company.cargoDocs.exceptions.customExceptions.userExceptions;

public class ResourceCannotRemoveActiveUserException extends RuntimeException {
    public ResourceCannotRemoveActiveUserException(String message) {
        super(message);
    }
}
