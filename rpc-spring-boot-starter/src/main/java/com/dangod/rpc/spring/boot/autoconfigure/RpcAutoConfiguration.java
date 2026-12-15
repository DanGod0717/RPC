package com.dangod.rpc.spring.boot.autoconfigure;

import com.dangod.rpc.common.loadbalancer.LoadBalancer;
import com.dangod.rpc.common.serialization.Serializer;
import com.dangod.rpc.core.loadbalancer.RoundRobinLoadBalancer;
import com.dangod.rpc.core.serialization.JacksonSerializer;
import com.dangod.rpc.spring.boot.RpcProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Initial Spring Boot auto-configuration for the RPC framework.
 *
 * <p>Network clients, servers and the registry lifecycle will be added in the next iteration.</p>
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "rpc", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(RpcProperties.class)
public class RpcAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(Serializer.class)
    public Serializer rpcSerializer(RpcProperties properties) {
        String name = properties.getSerializer();
        if (JacksonSerializer.NAME.equalsIgnoreCase(name)) {
            return new JacksonSerializer();
        }
        throw new IllegalStateException("Unsupported rpc.serializer: " + name + ", supported: " + JacksonSerializer.NAME);
    }

    @Bean
    @ConditionalOnMissingBean(LoadBalancer.class)
    public LoadBalancer rpcLoadBalancer(RpcProperties properties) {
        String name = properties.getLoadBalancer();
        if (RoundRobinLoadBalancer.NAME.equalsIgnoreCase(name)) {
            return new RoundRobinLoadBalancer();
        }
        throw new IllegalStateException(
                "Unsupported rpc.load-balancer: " + name + ", supported: " + RoundRobinLoadBalancer.NAME
        );
    }
}
