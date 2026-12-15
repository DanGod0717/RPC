package com.dangod.rpc.common.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A reachable provider instance for one service.
 */
public class ServiceNode implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String serviceName;
    private String host;
    private int port;
    private Map<String, String> metadata = new LinkedHashMap<>();

    public ServiceNode() {
    }

    public ServiceNode(String serviceName, String host, int port) {
        this(serviceName, host, port, null);
    }

    public ServiceNode(String serviceName, String host, int port, Map<String, String> metadata) {
        this.serviceName = serviceName;
        this.host = host;
        this.port = port;
        setMetadata(metadata);
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata == null ? new LinkedHashMap<>() : new LinkedHashMap<>(metadata);
    }

    public String getAddress() {
        return host + ":" + port;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ServiceNode that)) {
            return false;
        }
        return port == that.port
                && Objects.equals(serviceName, that.serviceName)
                && Objects.equals(host, that.host);
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceName, host, port);
    }

    @Override
    public String toString() {
        return "ServiceNode{"
                + "serviceName='" + serviceName + '\''
                + ", host='" + host + '\''
                + ", port=" + port
                + '}';
    }
}
