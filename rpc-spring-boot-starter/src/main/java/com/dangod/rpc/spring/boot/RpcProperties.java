package com.dangod.rpc.spring.boot;

import com.dangod.rpc.common.constants.RpcConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * External configuration for the RPC framework.
 */
@ConfigurationProperties(prefix = "rpc")
public class RpcProperties {

    private boolean enabled = true;
    private String namespace = RpcConstants.DEFAULT_NAMESPACE;
    private String serializer = RpcConstants.DEFAULT_SERIALIZER;
    private String loadBalancer = RpcConstants.DEFAULT_LOAD_BALANCER;
    private RegistryProperties registry = new RegistryProperties();
    private ProviderProperties provider = new ProviderProperties();
    private ConsumerProperties consumer = new ConsumerProperties();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public String getSerializer() {
        return serializer;
    }

    public void setSerializer(String serializer) {
        this.serializer = serializer;
    }

    public String getLoadBalancer() {
        return loadBalancer;
    }

    public void setLoadBalancer(String loadBalancer) {
        this.loadBalancer = loadBalancer;
    }

    public RegistryProperties getRegistry() {
        return registry;
    }

    public void setRegistry(RegistryProperties registry) {
        this.registry = registry;
    }

    public ProviderProperties getProvider() {
        return provider;
    }

    public void setProvider(ProviderProperties provider) {
        this.provider = provider;
    }

    public ConsumerProperties getConsumer() {
        return consumer;
    }

    public void setConsumer(ConsumerProperties consumer) {
        this.consumer = consumer;
    }

    public static class RegistryProperties {

        private String type = RpcConstants.DEFAULT_REGISTRY_TYPE;
        private List<String> addresses = new ArrayList<>();

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public List<String> getAddresses() {
            return addresses;
        }

        public void setAddresses(List<String> addresses) {
            this.addresses = addresses == null ? new ArrayList<>() : new ArrayList<>(addresses);
        }
    }

    public static class ProviderProperties {

        private int port = RpcConstants.DEFAULT_PROVIDER_PORT;
        private String advertiseHost;
        private long drainDelayMs = RpcConstants.DEFAULT_DRAIN_DELAY_MILLIS;
        private long drainTimeoutMs = RpcConstants.DEFAULT_DRAIN_TIMEOUT_MILLIS;

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public String getAdvertiseHost() {
            return advertiseHost;
        }

        public void setAdvertiseHost(String advertiseHost) {
            this.advertiseHost = advertiseHost;
        }

        public long getDrainDelayMs() {
            return drainDelayMs;
        }

        public void setDrainDelayMs(long drainDelayMs) {
            this.drainDelayMs = drainDelayMs;
        }

        public long getDrainTimeoutMs() {
            return drainTimeoutMs;
        }

        public void setDrainTimeoutMs(long drainTimeoutMs) {
            this.drainTimeoutMs = drainTimeoutMs;
        }
    }

    public static class ConsumerProperties {

        private long timeoutMs = RpcConstants.DEFAULT_REQUEST_TIMEOUT_MILLIS;

        public long getTimeoutMs() {
            return timeoutMs;
        }

        public void setTimeoutMs(long timeoutMs) {
            this.timeoutMs = timeoutMs;
        }
    }
}
