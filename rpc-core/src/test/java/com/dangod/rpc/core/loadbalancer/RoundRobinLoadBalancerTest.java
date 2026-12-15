package com.dangod.rpc.core.loadbalancer;

import com.dangod.rpc.common.exception.RpcErrorCode;
import com.dangod.rpc.common.exception.RpcException;
import com.dangod.rpc.common.model.RpcRequest;
import com.dangod.rpc.common.model.ServiceNode;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RoundRobinLoadBalancerTest {

    private final RoundRobinLoadBalancer loadBalancer = new RoundRobinLoadBalancer();

    @Test
    void shouldRotateOverCurrentNodes() {
        List<ServiceNode> nodes = List.of(
                new ServiceNode("user-service", "127.0.0.1", 9001),
                new ServiceNode("user-service", "127.0.0.1", 9002),
                new ServiceNode("user-service", "127.0.0.1", 9003)
        );

        List<Integer> selectedPorts = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            selectedPorts.add(loadBalancer.select(nodes, request()).getPort());
        }

        assertThat(selectedPorts).containsExactly(9001, 9002, 9003, 9001, 9002, 9003);
    }

    @Test
    void shouldFailFastWhenNoProviderIsAvailable() {
        assertThatThrownBy(() -> loadBalancer.select(List.of(), request()))
                .isInstanceOf(RpcException.class)
                .satisfies(error -> assertThat(((RpcException) error).getErrorCode())
                        .isEqualTo(RpcErrorCode.NO_PROVIDER));
    }

    private RpcRequest request() {
        return new RpcRequest(1L, "user-service", "ping", new String[0], new Object[0]);
    }
}
