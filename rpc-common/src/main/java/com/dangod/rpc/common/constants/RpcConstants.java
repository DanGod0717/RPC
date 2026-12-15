package com.dangod.rpc.common.constants;

/**
 * Framework-wide constants shared by the protocol, registry and configuration layers.
 */
public final class RpcConstants {

    private RpcConstants() {
    }

    public static final short PROTOCOL_MAGIC = 0x5250;
    public static final byte PROTOCOL_VERSION = 1;
    public static final int PROTOCOL_HEADER_LENGTH = 18;

    public static final int DEFAULT_PROVIDER_PORT = 9000;
    public static final int DEFAULT_MANAGEMENT_PORT = 8081;
    public static final int DEFAULT_MAX_FRAME_SIZE = 8 * 1024 * 1024;

    public static final long DEFAULT_REQUEST_TIMEOUT_MILLIS = 3_000L;
    public static final long DEFAULT_DRAIN_DELAY_MILLIS = 2_000L;
    public static final long DEFAULT_DRAIN_TIMEOUT_MILLIS = 10_000L;

    public static final String DEFAULT_NAMESPACE = "default";
    public static final String DEFAULT_REGISTRY_TYPE = "etcd";
    public static final String DEFAULT_SERIALIZER = "json";
    public static final String DEFAULT_LOAD_BALANCER = "round-robin";

    /**
     * Optional request attachment used by consistent-hash routing.
     */
    public static final String ROUTING_KEY_ATTACHMENT = "rpc.routing-key";
}
