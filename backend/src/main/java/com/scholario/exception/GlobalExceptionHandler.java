package com.scholario.exception;

import com.scholario.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public static class AppException extends RuntimeException {
        private final HttpStatus status;

        public AppException(HttpStatus status, String msg) {
            super(msg);
            this.status = status;
        }

        public HttpStatus getStatus() { return status; }
        public static AppException badRequest(String m) { return new AppException(HttpStatus.BAD_REQUEST, m); }
        public static AppException notFound(String m) { return new AppException(HttpStatus.NOT_FOUND, m); }
        public static AppException conflict(String m) { return new AppException(HttpStatus.CONFLICT, m); }
        public static AppException forbidden(String m) { return new AppException(HttpStatus.FORBIDDEN, m); }
        public static AppException unauthorized(String m) { return new AppException(HttpStatus.UNAUTHORIZED, m); }
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> handleApp(AppException ex) {
        return ResponseEntity.status(ex.getStatus()).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleVal(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(ApiResponse.error(msg));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Forbidden: insufficient SCHOLARIO role privileges"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(ex.getMessage() != null ? ex.getMessage() : "Internal server error"));
    }
}
