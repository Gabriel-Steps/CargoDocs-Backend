package com.company.cargoDocs.exceptions;

import com.company.cargoDocs.exceptions.customExceptions.*;
import com.company.cargoDocs.exceptions.customExceptions.authExceptions.ResourceInactiveUserLoginNotAllowedException;
import com.company.cargoDocs.exceptions.customExceptions.storageExceptions.ResourceEmptyFileException;
import com.company.cargoDocs.exceptions.customExceptions.storageExceptions.ResourceFileTooLargeException;
import com.company.cargoDocs.exceptions.customExceptions.storageExceptions.ResourceInvalidFileTypeException;
import com.company.cargoDocs.exceptions.customExceptions.userExceptions.ResourceCannotRemoveActiveUserException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(
            ResourceNotFoundException exception) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleAlreadyExists(
            ResourceAlreadyExistsException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(InvalidStatusException.class)
    public ResponseEntity<Map<String, String>> handleInvalidStatusChange(
            InvalidStatusException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(ResourceEmptyFileException.class)
    public ResponseEntity<Map<String, String>> handleEmptyFile(
            ResourceEmptyFileException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(ResourceInvalidFileTypeException.class)
    public ResponseEntity<Map<String, String>> handleInvalidFileType(
            ResourceInvalidFileTypeException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(ResourceFileTooLargeException.class)
    public ResponseEntity<Map<String, String>> handleFileTooLarge(
            ResourceFileTooLargeException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(ResourceInactiveUserLoginNotAllowedException.class)
    public ResponseEntity<Map<String, String>> handleInactiveUserLoginNotAllowed(
            ResourceInactiveUserLoginNotAllowedException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(ResourceCannotRemoveActiveUserException.class)
    public ResponseEntity<Map<String, String>> handleCannotRemoveActiveUser(
            ResourceCannotRemoveActiveUserException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
            MethodArgumentNotValidException exception) {

        String errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": "
                        + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return ResponseEntity.badRequest()
                .body(Map.of("error", errors));
    }
}
