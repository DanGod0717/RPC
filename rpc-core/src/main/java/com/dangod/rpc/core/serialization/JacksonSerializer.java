package com.dangod.rpc.core.serialization;

import com.dangod.rpc.common.exception.RpcErrorCode;
import com.dangod.rpc.common.exception.RpcException;
import com.dangod.rpc.common.serialization.Serializer;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Objects;

/**
 * JSON serializer backed by Jackson.
 */
public class JacksonSerializer implements Serializer {

    public static final String NAME = "json";

    private final ObjectMapper objectMapper;

    public JacksonSerializer() {
        this(new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false));
    }

    public JacksonSerializer(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public byte[] serialize(Object object) {
        try {
            return objectMapper.writeValueAsBytes(object);
        } catch (JsonProcessingException e) {
            throw new RpcException(RpcErrorCode.SERIALIZATION_ERROR, "JSON serialization failed", e);
        }
    }

    @Override
    public <T> T deserialize(byte[] data, Type type) {
        if (data == null || data.length == 0) {
            return null;
        }
        try {
            JavaType javaType = objectMapper.getTypeFactory().constructType(type);
            return objectMapper.readValue(data, javaType);
        } catch (IOException e) {
            throw new RpcException(RpcErrorCode.SERIALIZATION_ERROR, "JSON deserialization failed", e);
        }
    }
}
