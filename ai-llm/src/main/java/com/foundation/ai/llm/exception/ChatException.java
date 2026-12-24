package com.foundation.ai.llm.exception;

/** 聊天调用失败。调用方按错误码处理，无需依赖具体 Provider 或 HTTP 客户端。 */
public final class ChatException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public enum Code {
        INVALID_REQUEST,
        MODEL_NOT_FOUND,
        INVALID_CONFIGURATION,
        PROVIDER_FAILURE,
        INVALID_RESPONSE
    }

    private final Code code;
    private final Integer httpStatus;

    public ChatException(Code code, String message) {
        this(code, message, null, null);
    }

    public ChatException(Code code, String message, Throwable cause) {
        this(code, message, null, cause);
    }

    public ChatException(Code code, String message, Integer httpStatus, Throwable cause) {
        super(message, cause);
        this.code = java.util.Objects.requireNonNull(code, "code");
        this.httpStatus = httpStatus;
    }

    public Code getCode() {
        return code;
    }

    /** 无 HTTP 错误状态时返回 null。 */
    public Integer getHttpStatus() {
        return httpStatus;
    }
}
