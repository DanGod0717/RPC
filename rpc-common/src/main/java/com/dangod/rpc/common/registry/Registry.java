package com.dangod.rpc.common.registry;

import com.dangod.rpc.common.model.ServiceNode;

import java.util.List;
import java.util.function.Consumer;

/**
 * Service registry abstraction. Implementations may use Etcd or another registry system.
 */
public interface Registry extends AutoCloseable {

    void register(ServiceNode node);

    void unregister(ServiceNode node);

    List<ServiceNode> lookup(String serviceName);

    /**
     * Subscribe to node-list changes for one service.
     *
     * @param serviceName service name
     * @param listener    invoked with the latest snapshot whenever nodes change
     */
    void subscribe(String serviceName, Consumer<List<ServiceNode>> listener);

    @Override
    default void close() {
    }
}
