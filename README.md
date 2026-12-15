# RPC Framework

基于 Java 17、Vert.x、Etcd 和 Spring Boot 3 的轻量级 RPC 框架。

- 仓库：https://github.com/DanGod0717/RPC
- 当前版本：`0.1.0-SNAPSHOT`
- 当前阶段：**Step 1 — 多模块骨架与公共契约**

> 说明：当前阶段只完成了框架骨架、公共接口和基础组件，尚未实现网络传输、动态代理和注册中心。不要把当前版本当成可调用的 RPC 框架。

## 文档

- [RPC框架项目文档.md](RPC框架项目文档.md)：项目定位、架构、协议、部署与验收
- [RPC框架功能需求说明.md](RPC框架功能需求说明.md)：功能优先级和 P0/P1/P2 清单
- [RPC框架技术栈说明.md](RPC框架技术栈说明.md)：技术选型、依赖和版本策略

## 模块结构

| 模块 | 作用 | 当前状态 |
| --- | --- | --- |
| `rpc-common` | 请求/响应、服务节点、异常、协议常量、序列化/注册中心/负载均衡接口 | 已完成公共契约 |
| `rpc-core` | 动态代理、协议编解码、Vert.x 传输、序列化、负载均衡、节点缓存 | 已有 JSON 序列化器和轮询负载均衡 |
| `rpc-registry-etcd` | 基于 Etcd + Jetcd 的注册中心实现 | 已建模块和依赖，待实现 |
| `rpc-spring-boot-starter` | 自动配置、注解、配置绑定和生命周期管理 | 已有基础配置、注解和默认 Bean |
| `rpc-reference-api` | provider/consumer 共享的服务接口和 DTO | 已提供 `UserService` 示例 |
| `rpc-reference-provider` | 可独立部署的参考提供方应用 | 已建 Spring Boot 启动壳 |
| `rpc-reference-consumer` | 可独立部署的参考消费方应用 | 已建 Spring Boot 启动壳 |

## 当前已具备

- Maven 多模块工程和统一依赖管理；
- 父 POM 统一 JDK 17、Spring Boot 3.2.5、Vert.x 4.5.8、Jetcd 0.7.7；
- `RpcRequest`、`RpcResponse`、`ServiceNode`、`RpcException`、`RpcErrorCode`；
- `Serializer`、`Registry`、`LoadBalancer` 扩展接口；
- 基于 Jackson 的 `JacksonSerializer`；
- 基于 `AtomicInteger` 的 `RoundRobinLoadBalancer`；
- `@RpcService`、`@RpcReference` 注解；
- `rpc.*` 配置属性和基础自动配置；
- 序列化、负载均衡基础单元测试。

## 当前未完成

以下能力属于后续步骤，目前调用会失败或尚未接入：

- 自定义 RPC 协议帧的编解码；
- Vert.x TCP Server/Client；
- 消费方 JDK 动态代理和请求发送；
- 提供方服务导出、请求分发和反射调用；
- Etcd 注册中心、租约、Watch 和节点监听；
- 一致性哈希负载均衡；
- 消费端本地节点缓存；
- Starter 的注解扫描、代理注入、注册和优雅停机；
- Actuator 探针、Micrometer 指标和部署配置。

## 构建

要求：

- JDK 17 或更高版本；
- Maven 3.9 或更高版本。

```bash
mvn -B clean test
```

当前阶段建议先运行该命令，确认所有模块和基础测试通过。

## 下一步

Step 2 的目标是打通一条不依赖注册中心的直连 RPC 链路：

1. 定义协议头、帧模型和编解码器；
2. 基于 Vert.x TCP 实现 Server/Client；
3. 实现消费方代理和 `requestId` 关联；
4. 实现提供方服务导出、方法分发和异常响应；
5. 增加协议粘包/拆包、非法帧和端到端调用测试。

完成直连调用后，再接入 Etcd 注册中心、消费端缓存、一致性哈希和 Spring Boot 生命周期能力。
