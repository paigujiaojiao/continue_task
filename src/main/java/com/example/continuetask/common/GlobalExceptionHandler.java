package com.example.continuetask.common;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .findFirst()
                .orElse("BAD_REQUEST");
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(400, msg));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotReadable(HttpMessageNotReadableException e) {
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(400, "INVALID_JSON_BODY"));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException e) {
        String msg = e.getMessage() == null ? "INVALID_PARAM" : e.getMessage();
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(400, msg));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleHandlerMethodValidation(
            HttpServletRequest request,
            HandlerMethodValidationException e
    ) {
        String uri = request == null ? "" : request.getRequestURI();
        String msg = (uri != null && uri.contains("/oss/policy"))
                ? "FILE_NAME_REQUIRED"
                : "INVALID_PARAM";
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(400, msg));
    }

    @ExceptionHandler(BizException.class)
    public ResponseEntity<ApiResponse<Void>> handleBiz(BizException e) {
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(403, "ACCESS_DENIED"));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataAccess(DataAccessException e) {
        if (e instanceof DuplicateKeyException) {
            return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(409, "USERNAME_EXISTS"));
        }
        log.error("Database error", e);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(503, "DATABASE_ERROR"));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<ApiResponse<Void>> handleIllegal(RuntimeException e) {
        String msg = e.getMessage() == null || e.getMessage().isBlank() ? "INTERNAL_ERROR" : e.getMessage();
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(500, msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleOther(HttpServletRequest request, Exception e) {
        log.error("Unhandled error {} {}", request.getMethod(), request.getRequestURI(), e);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.fail(500, "INTERNAL_ERROR"));
    }
}

