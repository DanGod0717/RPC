package com.dangod.rpc.core.serialization;

import com.dangod.rpc.common.exception.RpcErrorCode;
import com.dangod.rpc.common.model.RpcRequest;
import com.dangod.rpc.common.model.RpcResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Type;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JacksonSerializerTest {

    private final JacksonSerializer serializer = new JacksonSerializer();

    @Test
    void shouldRoundTripRpcRequest() {
        RpcRequest request = new RpcRequest(
                42L,
                "com.dangod.rpc.reference.api.UserService",
                "getById",
                new String[]{"java.lang.Long"},
                new Object[]{7L}
        );
        request.putAttachment("traceId", "trace-001");

        byte[] bytes = serializer.serialize(request);
        RpcRequest restored = serializer.deserialize(bytes, RpcRequest.class);

        assertThat(restored.getRequestId()).isEqualTo(42L);
        assertThat(restored.getServiceName()).isEqualTo("com.dangod.rpc.reference.api.UserService");
        assertThat(restored.getMethodName()).isEqualTo("getById");
        assertThat(restored.getParameterTypeNames()).containsExactly("java.lang.Long");
        assertThat(restored.getArguments()).hasSize(1);
        assertThat(((Number) restored.getArguments()[0]).longValue()).isEqualTo(7L);
        assertThat(restored.getAttachment("traceId")).isEqualTo("trace-001");
    }

    @Test
    void shouldRoundTripSuccessAndFailureResponses() {
        RpcResponse success = serializer.deserialize(
                serializer.serialize(RpcResponse.success(7L, "ok")),
                RpcResponse.class
        );
        assertThat(success.getRequestId()).isEqualTo(7L);
        assertThat(success.isSuccess()).isTrue();
        assertThat(success.getData()).isEqualTo("ok");

        RpcResponse failure = serializer.deserialize(
                serializer.serialize(RpcResponse.failure(8L, RpcErrorCode.NO_PROVIDER, null)),
                RpcResponse.class
        );
        assertThat(failure.getRequestId()).isEqualTo(8L);
        assertThat(failure.isSuccess()).isFalse();
        assertThat(failure.getErrorCode()).isEqualTo("1001");
        assertThat(failure.getErrorMessage()).isEqualTo("no available provider");
    }

    @Test
    void shouldDeserializeGenericType() {
        Type type = new TypeReference<List<String>>() {
        }.getType();

        List<String> restored = serializer.deserialize(serializer.serialize(List.of("a", "b")), type);

        assertThat(restored).containsExactly("a", "b");
    }
}
