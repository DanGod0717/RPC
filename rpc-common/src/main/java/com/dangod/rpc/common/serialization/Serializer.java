package com.dangod.rpc.common.serialization;

import java.lang.reflect.Type;

/**
 * SPI for RPC payload serialization.
 *
 * <p>Implementations must be thread-safe after construction.</p>
 */
public interface Serializer {

    /**
     * Stable name used by configuration and protocol headers.
     */
    String name();

    byte[] serialize(Object object);

    <T> T deserialize(byte[] data, Type type);

    default <T> T deserialize(byte[] data, Class<T> type) {
        return deserialize(data, (Type) type);
    }
}
