package com.sunlightnote.global.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // 1) IllegalArgumentException 공통 처리
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        ErrorCode errorCode = ErrorCode.BAD_REQUEST;
        ErrorResponse body = new ErrorResponse(
                errorCode.getStatus(),
                ex.getMessage(), // 기존 메시지 그대로
                request.getRequestURI());

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(body);
    }

    // 2) ExternalApiException 처리 (외부 API 호출 실패)
    @ExceptionHandler(ExternalApiException.class)
    public ResponseEntity<ErrorResponse> handleExternalApiException(
            ExternalApiException ex,
            HttpServletRequest request) {

        ErrorCode errorCode = ErrorCode.INTERNAL_SERVER_ERROR;
        ErrorResponse body = new ErrorResponse(
                errorCode.getStatus(),
                ex.getMessage(), // 외부 API 오류 메시지
                request.getRequestURI());

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(body);
    }

    // 3) FileUploadException 처리 (파일 업로드 실패)
    @ExceptionHandler(FileUploadException.class)
    public ResponseEntity<ErrorResponse> handleFileUploadException(
            FileUploadException ex,
            HttpServletRequest request) {

        ErrorCode errorCode = ErrorCode.BAD_REQUEST;
        ErrorResponse body = new ErrorResponse(
                errorCode.getStatus(),
                ex.getMessage(), // 파일 업로드 오류 메시지
                request.getRequestURI());

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(body);
    }

    // 4) RuntimeException 처리
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handle(RuntimeException e) {
        return ResponseEntity
                .badRequest()
                .body(Map.of("message", e.getMessage()));
    }

}
