package com.dangod.rpc.common.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * RPC request payload sent from a consumer to a provider.
 */
public class RpcRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private long requestId;
    private String serviceName;
    private String methodName;
    private String[] parameterTypeNames;
    private Object[] arguments;
    private Map<String, String> attachments = new LinkedHashMap<>();

    public RpcRequest() {
    }

    public RpcRequest(long requestId,
                      String serviceName,
                      String methodName,
                      String[] parameterTypeNames,
                      Object[] arguments) {
        this.requestId = requestId;
        this.serviceName = serviceName;
        this.methodName = methodName;
        this.parameterTypeNames = parameterTypeNames;
        this.arguments = arguments;
    }

    public long getRequestId() {
        return requestId;
    }

    public void setRequestId(long requestId) {
        this.requestId = requestId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public String[] getParameterTypeNames() {
        return parameterTypeNames;
    }

    public void setParameterTypeNames(String[] parameterTypeNames) {
        this.parameterTypeNames = parameterTypeNames;
    }

    public Object[] getArguments() {
        return arguments;
    }

    public void setArguments(Object[] arguments) {
        this.arguments = arguments;
    }

    public Map<String, String> getAttachments() {
        return attachments;
    }

    public void setAttachments(Map<String, String> attachments) {
        this.attachments = attachments == null ? new LinkedHashMap<>() : attachments;
    }

    public String getAttachment(String name) {
        return attachments == null ? null : attachments.get(name);
    }

    public void putAttachment(String name, String value) {
        if (attachments == null) {
            attachments = new LinkedHashMap<>();
        }
        attachments.put(name, value);
    }
}
