package com.sunlightnote.global.exception;

/**
 * 외부 API 호출 관련 예외 처리 클래스
 * (GMS OpenAI API, 기상청 API 등 외부 서비스 호출 시 발생하는 예외)
 */
public class ExternalApiException extends RuntimeException {

    public ExternalApiException(String message) {
        super(message);
    }

    public ExternalApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
