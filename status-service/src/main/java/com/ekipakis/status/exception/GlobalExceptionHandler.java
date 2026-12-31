package com.ekipakis.status.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            ResourceNotFoundException exception,
            HttpServletRequest request) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(
                        new ApiErrorResponse(
                                LocalDateTime.now(),
                                404,
                                "Not Found",
                                exception.getMessage(),
                                request.getRequestURI(),
                                null
                        )
                );
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusiness(
            BusinessException exception,
            HttpServletRequest request) {

        return ResponseEntity
                .badRequest()
                .body(
                        new ApiErrorResponse(
                                LocalDateTime.now(),
                                400,
                                "Bad Request",
                                exception.getMessage(),
                                request.getRequestURI(),
                                null
                        )
                );
    }

    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthorization(
            AuthorizationException exception,
            HttpServletRequest request) {

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(
                        new ApiErrorResponse(
                                LocalDateTime.now(),
                                403,
                                "Forbidden",
                                exception.getMessage(),
                                request.getRequestURI(),
                                null
                        )
                );
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<ApiErrorResponse> handleExternal(
            ExternalServiceException exception,
            HttpServletRequest request) {

        return ResponseEntity
                .status(
                        HttpStatus.SERVICE_UNAVAILABLE
                )
                .body(
                        new ApiErrorResponse(
                                LocalDateTime.now(),
                                503,
                                "Service Unavailable",
                                exception.getMessage(),
                                request.getRequestURI(),
                                null
                        )
                );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {

        Map<String, String> errors =
                new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        return ResponseEntity
                .badRequest()
                .body(
                        new ApiErrorResponse(
                                LocalDateTime.now(),
                                400,
                                "Validation Error",
                                "Gönderilen bilgiler geçersiz.",
                                request.getRequestURI(),
                                errors
                        )
                );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadable(
            HttpMessageNotReadableException exception,
            HttpServletRequest request) {

        return ResponseEntity
                .badRequest()
                .body(
                        new ApiErrorResponse(
                                LocalDateTime.now(),
                                400,
                                "Bad Request",
                                "İstek gövdesindeki alanlardan biri hatalı formatta.",
                                request.getRequestURI(),
                                null
                        )
                );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneral(
            Exception exception,
            HttpServletRequest request) {

        return ResponseEntity
                .status(
                        HttpStatus.INTERNAL_SERVER_ERROR
                )
                .body(
                        new ApiErrorResponse(
                                LocalDateTime.now(),
                                500,
                                "Internal Server Error",
                                "Beklenmeyen bir sistem hatası oluştu.",
                                request.getRequestURI(),
                                null
                        )
                );
    }
}