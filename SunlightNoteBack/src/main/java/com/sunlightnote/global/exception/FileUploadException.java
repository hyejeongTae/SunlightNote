package com.sunlightnote.global.exception;

/**
 * 파일 업로드 관련 예외 처리 클래스
 */
public class FileUploadException extends RuntimeException {

    public FileUploadException(String message) {
        super(message);
    }

    public FileUploadException(String message, Throwable cause) {
        super(message, cause);
    }
}
