package com.dangod.rpc.common.loadbalancer;

import com.dangod.rpc.common.model.RpcRequest;
import com.dangod.rpc.common.model.ServiceNode;

import java.util.List;

/**
 * Provider selection strategy for one RPC call.
 */
public interface LoadBalancer {

    /**
     * Stable name used by configuration.
     */
    String name();

    /**
     * Select one node from the current candidates.
     *
     * @throws com.dangod.rpc.common.exception.RpcException when no candidate is available
     */
    ServiceNode select(List<ServiceNode> nodes, RpcRequest request);
}
