package com.dangod.rpc.core.loadbalancer;

import com.dangod.rpc.common.exception.RpcErrorCode;
import com.dangod.rpc.common.exception.RpcException;
import com.dangod.rpc.common.loadbalancer.LoadBalancer;
import com.dangod.rpc.common.model.RpcRequest;
import com.dangod.rpc.common.model.ServiceNode;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rotates requests over the current provider snapshot.
 */
public class RoundRobinLoadBalancer implements LoadBalancer {

    public static final String NAME = "round-robin";

    private final AtomicInteger counter = new AtomicInteger();

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public ServiceNode select(List<ServiceNode> nodes, RpcRequest request) {
        if (nodes == null || nodes.isEmpty()) {
            String serviceName = request == null ? null : request.getServiceName();
            throw new RpcException(
                    RpcErrorCode.NO_PROVIDER,
                    "No available provider" + (serviceName == null ? "" : " for service: " + serviceName)
            );
        }
        int index = Math.floorMod(counter.getAndIncrement(), nodes.size());
        return nodes.get(index);
    }
}
