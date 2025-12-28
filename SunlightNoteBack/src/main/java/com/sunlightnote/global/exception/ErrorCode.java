package com.sunlightnote.global.exception;

public enum ErrorCode {

    BAD_REQUEST(400, "BAD_REQUEST", "잘못된 요청입니다."),
    NOT_FOUND(404, "NOT_FOUND", "요청한 데이터를 찾을 수 없습니다."),
    INTERNAL_SERVER_ERROR(500, "INTERNAL_SERVER_ERROR", "서버 오류입니다.");

    private final int status;
    private final String code;
    private final String defaultMessage;

    ErrorCode(int status, String code, String defaultMessage) {
        this.status = status;
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public int getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }

}
