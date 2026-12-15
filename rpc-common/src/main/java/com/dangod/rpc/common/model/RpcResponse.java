package com.dangod.rpc.common.model;

import com.dangod.rpc.common.exception.RpcErrorCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * RPC response payload returned from a provider to a consumer.
 */
public class RpcResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private long requestId;
    private boolean success;
    private String errorCode;
    private String errorMessage;
    private Object data;

    public RpcResponse() {
    }

    public RpcResponse(long requestId,
                       boolean success,
                       String errorCode,
                       String errorMessage,
                       Object data) {
        this.requestId = requestId;
        this.success = success;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.data = data;
    }

    public static RpcResponse success(long requestId, Object data) {
        return new RpcResponse(requestId, true, null, null, data);
    }

    public static RpcResponse failure(long requestId, RpcErrorCode errorCode, String errorMessage) {
        String message = errorMessage == null || errorMessage.isBlank()
                ? errorCode.getDefaultMessage()
                : errorMessage;
        return new RpcResponse(requestId, false, String.valueOf(errorCode.getCode()), message, null);
    }

    public static RpcResponse failure(long requestId, String errorCode, String errorMessage) {
        return new RpcResponse(requestId, false, errorCode, errorMessage, null);
    }

    public long getRequestId() {
        return requestId;
    }

    public void setRequestId(long requestId) {
        this.requestId = requestId;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
