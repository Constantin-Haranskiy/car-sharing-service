package com.car.service.core.exception;

import io.jsonwebtoken.JwtException;
import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CustomGlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        List<String> errors = ex
                .getBindingResult()
                .getAllErrors()
                .stream()
                .map(this::getErrorMessage)
                .collect(Collectors.toList());
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAllExceptions(Exception ex) {
        return new ResponseEntity<>("An unexpected error occurred. " + ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleEntityNotFoundException(EntityNotFoundException ex) {
        return new ResponseEntity<>("Entity not found exception occurred. " + ex.getMessage(),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(RegistrationException.class)
    public ResponseEntity<String> handleRegistrationException(RegistrationException ex) {
        return new ResponseEntity<>("An error occurred during registration. " + ex.getMessage(),
                HttpStatus.CONFLICT);
    }

    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<String> handleAuthorizationException(AuthorizationException ex) {
        return new ResponseEntity<>("An authorization error occurred. " + ex.getMessage(),
                HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleAccessDeniedException(AccessDeniedException ex) {
        return new ResponseEntity<>("Access denied. " + ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(EntityAlreadyExistsException.class)
    public ResponseEntity<String> handleEntityAlreadyExistsException(
            EntityAlreadyExistsException ex) {
        return new ResponseEntity<>(
                "An error occurred because entity already exists. " + ex.getMessage(),
                HttpStatus.CONFLICT);
    }

    @ExceptionHandler(InvalidEntityStateException.class)
    public ResponseEntity<String> handleInvalidEntityStateException(
            InvalidEntityStateException ex) {
        return new ResponseEntity<>("Invalid entity state exception occurred. " + ex.getMessage(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(SendNotificationException.class)
    public ResponseEntity<String> handleSendNotificationException(SendNotificationException ex) {
        return new ResponseEntity<>(
                "An error occurred during sending notification. " + ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(StripeSessionException.class)
    public ResponseEntity<String> handleStripeSessionException(StripeSessionException ex) {
        return new ResponseEntity<>("Stripe session error occurred. " + ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<String> handleAuthenticationException(AuthenticationException ex) {
        return new ResponseEntity<>("An error occurred during authentication. " + ex.getMessage(),
                HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(ResourceUnavailableException.class)
    public ResponseEntity<String> handleResourceUnavailableException(
            ResourceUnavailableException ex) {
        return new ResponseEntity<>("Resource unavailable exception occurred. " + ex.getMessage(),
                HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<String> handleJwtException(JwtException ex) {
        return new ResponseEntity<>("JWT exception occurred. " + ex.getMessage(),
                HttpStatus.UNAUTHORIZED);
    }

    private String getErrorMessage(ObjectError e) {
        if (e instanceof FieldError fieldError) {
            String field = fieldError.getField();
            String message = e.getDefaultMessage();
            return field + " field " + message;
        }

        return e.getDefaultMessage();
    }
}
