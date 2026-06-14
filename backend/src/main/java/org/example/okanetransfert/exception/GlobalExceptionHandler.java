package org.example.okanetransfert.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.FieldError;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /*
     * Handles invalid, expired, or already revoked refresh tokens.
     * This is an authentication/session problem, so we return 401.
     */
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<?> handleInvalidRefreshToken(InvalidRefreshTokenException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "message", exception.getMessage()
        ));
    }

    /*
     * Handles wrong email/password during login.
     * We do not expose technical Spring Security messages to the frontend.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> handleBadCredentials(BadCredentialsException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "message", "Invalid email or password"
        ));
    }

    /*
     * Handles disabled accounts if Spring Security detects that the account is disabled.
     */
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<?> handleDisabledAccount(DisabledException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                "message", "User account is disabled"
        ));
    }

    /*
     * Handles access denied errors.
     * Example: an AGENT trying to access an ADMIN endpoint.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                "message", "Access denied"
        ));
    }

    /*
     * Handles validation errors from DTOs annotated with @Valid.
     * Example: missing email, invalid email format, missing refreshToken, etc.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationErrors(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new HashMap<>();

        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "message", "Validation failed",
                "errors", errors
        ));
    }

    /*
     * Handles validation errors from request parameters.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolation(ConstraintViolationException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "message", exception.getMessage()
        ));
    }

    /*
     * Handles invalid JSON request bodies.
     * Example: malformed JSON or wrong data type.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleInvalidRequestBody(HttpMessageNotReadableException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "message", "Invalid request body"
        ));
    }

    /*
     * Generic fallback for business errors currently thrown as RuntimeException.
     * Examples:
     * - Email already exists
     * - CIN already exists
     * - Please verify your email before logging in
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntimeException(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "message", exception.getMessage()
        ));
    }

    /*
     * Final fallback for unexpected technical errors.
     * This prevents Tomcat HTML error pages from being returned.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericException(Exception exception) {
        exception.printStackTrace();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "message", "Internal server error"
        ));
    }
}