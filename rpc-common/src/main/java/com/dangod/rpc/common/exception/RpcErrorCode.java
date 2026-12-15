package com.dangod.rpc.common.exception;

/**
 * Framework-level error codes. Business exceptions are reported separately by the provider.
 */
public enum RpcErrorCode {

    UNKNOWN(0, "unknown error"),
    NO_PROVIDER(1001, "no available provider"),
    TIMEOUT(1002, "request timeout"),
    CONNECTION_FAILED(1003, "connection failed"),
    SERIALIZATION_ERROR(1004, "serialization error"),
    PROTOCOL_ERROR(1005, "protocol error"),
    METHOD_NOT_FOUND(1006, "method not found"),
    INVOCATION_ERROR(1007, "remote invocation error");

    private final int code;
    private final String defaultMessage;

    RpcErrorCode(int code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public int getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
