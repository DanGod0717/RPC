package com.dangod.rpc.common.exception;

/**
 * Unchecked exception raised by the RPC framework.
 */
public class RpcException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final RpcErrorCode errorCode;

    public RpcException(RpcErrorCode errorCode) {
        this(errorCode, errorCode.getDefaultMessage(), null);
    }

    public RpcException(RpcErrorCode errorCode, String message) {
        this(errorCode, message, null);
    }

    public RpcException(RpcErrorCode errorCode, Throwable cause) {
        this(errorCode, errorCode.getDefaultMessage(), cause);
    }

    public RpcException(RpcErrorCode errorCode, String message, Throwable cause) {
        super(message != null && !message.isBlank() ? message : errorCode.getDefaultMessage(), cause);
        this.errorCode = errorCode;
    }

    public RpcErrorCode getErrorCode() {
        return errorCode;
    }
}
