# RPC 框架技术栈说明

> 适用项目：RPC 框架（2024 年 1 月 – 2024 年 4 月）  
> 文档用途：定义首版可部署版本的核心技术栈、关键依赖、版本策略和不引入的技术。  
> 关联文档：[RPC框架项目文档.md](<RPC框架项目文档.md>)、[RPC框架功能需求说明.md](<RPC框架功能需求说明.md>)

## 1. 核心技术栈

| 层次 | 技术 | 用途 |
| --- | --- | --- |
| 语言 | Java 17 LTS | 动态代理、反射、并发和线程池 |
| 构建 | Maven 3.9 + Maven Wrapper | 多模块构建、打包和版本管理 |
| 应用框架 | Spring Boot 3.x | 配置绑定、自动配置、生命周期管理 |
| RPC 传输 | Vert.x 4.x Core | 用 TCP Server/Client 收发自定义协议 |
| 服务注册与发现 | Etcd 3.5.x + Jetcd | 服务注册、租约、发现和 Watch |
| 消费者代理 | JDK 动态代理 | 让业务代码通过接口调用远程服务 |
| 协议 | 基于 Vert.x TCP 的自定义二进制协议 | 实现帧头、请求与响应、粘包/拆包、请求 ID |
| 序列化 | Jackson JSON 序列化 | 请求、响应和异常的编码与解码 |
| SPI 扩展 | Java ServiceLoader | 支持替换注册中心、序列化器等实现 |
| 日志 | SLF4J + Logback | 框架日志和请求日志 |
| 测试 | JUnit 5 + AssertJ + Mockito | 单元测试和集成测试 |

## 2. 技术选型说明

### 2.1 Java 17 LTS

RPC 框架主要使用 JVM 能力完成：

- 通过反射定位并调用服务实现方法；
- 通过 JDK 动态代理生成消费方接口代理；
- 通过线程池、并发容器和线程安全对象处理并发调用；
- 通过 `ServiceLoader` 或自定义机制加载 SPI 实现。

选择 LTS 版本是为了获得长期维护的支持和稳定的运行时行为。Java 17 与 Spring Boot 3.x、Vert.x 4.x 的版本兼容性也较好。

### 2.2 Maven 3.9 + Maven Wrapper

使用 Maven 多模块工程组织以下模块：

```text
rpc-common
rpc-core
rpc-registry-etcd
rpc-spring-boot-starter
rpc-reference-api
rpc-reference-provider
rpc-reference-consumer
```

Maven 负责：

- 统一依赖版本和传递依赖；
- 分模块编译、测试、打包；
- 生成 provider/consumer 的可执行 JAR；
- 通过 Maven Wrapper 固定 Maven 版本，保证不同机器构建结果一致。

### 2.3 Spring Boot 3.x

Spring Boot 用于 provider 和 consumer 应用的启动、配置和集成，而不是替代 RPC 内核。它主要提供：

- 配置绑定：注册中心地址、命名空间、RPC 端口、发布地址、超时、序列化器、负载均衡器和管理端口；
- 自动配置：RPC 框架通过自研的 `rpc-spring-boot-starter` 提供组件装配；
- 注解扫描：扫描服务暴露注解和消费方注入点；
- 生命周期管理：与应用启动、关闭和健康检查对接；
- 条件装配：允许用户自定义 Bean 覆盖默认实现。

RPC 框架自身会提供一个独立 Starter 模块，依赖 `spring-boot-autoconfigure`，而不是把所有自动配置代码直接写进业务应用。

### 2.4 Vert.x 4.x Core

Vert.x 用于实现 RPC 的网络传输层：

- 使用 `Vertx`、`NetServer` 和 `NetClient` 提供 TCP 服务端与客户端；
- 使用 EventLoop 处理网络读写和协议编解码；
- 业务方法通过 Worker 线程池执行，避免阻塞 EventLoop；
- 通过自定义解码器处理 TCP 粘包、拆包和帧边界。

Vert.x 底层使用 Netty，项目只需要引入 `vertx-core`，不需要再单独直接引入 Netty API。协议层需要自行实现帧头、长度字段、消息类型、请求 ID、序列化类型和状态码。

### 2.5 Etcd 3.5.x + Jetcd

Etcd 是独立部署的注册中心，Jetcd 是 Java 客户端。具体职责包括：

- 服务提供方启动时写入节点信息；
- 通过 Lease 保存节点并定时续约；
- 消费方按服务名查询节点列表；
- 通过 Watch 接收节点新增、删除和地址变化；
- 应用正常关闭时注销节点，异常退出时依靠租约过期清理节点。

Etcd 既可以是单节点部署，也可以是 3 或 5 节点集群。两台机器做功能验证时，Etcd 可以和 provider 部署在同一台机器上；如果要获得高可用，再考虑独立集群。Etcd 不是 RPC 请求的中间网关，RPC 请求由 consumer 直接连接 provider。

### 2.6 JDK 动态代理

消费方通过 `java.lang.reflect.Proxy` 为服务接口生成代理对象，业务代码只面向接口编程。代理的调用处理器负责：

- 获取服务名、方法名、参数类型和参数值；
- 生成 `requestId`；
- 查询本地节点缓存并执行负载均衡；
- 序列化请求并发送；
- 等待响应、处理超时和异常。

动态代理是 JDK 自带能力，不需要额外依赖；限制是只能代理接口，不能直接代理具体类。

### 2.7 自定义二进制协议

由于 HTTP 头部字段较多，项目在 Vert.x TCP 之上实现自定义 RPC 协议。协议需要包含：

- 魔数、版本、消息类型、序列化类型、状态；
- `requestId`；
- 消息体长度；
- 请求/响应消息体。

需要处理的细节包括 TCP 粘包/拆包、最大帧长度、非法帧校验和协议版本兼容。协议字段的完整设计见项目文档。

### 2.8 Jackson JSON 序列化

首版建议使用 Jackson 作为默认序列化实现：

- 请求参数、返回值和异常信息可以序列化为 JSON；
- 响应反序列化时按方法返回类型进行转换；
- Spring Boot 生态已经广泛使用 Jackson，依赖和配置成本较低。

后续可以通过 SPI 增加 JDK 原生序列化、Hessian、Protostuff 等实现。新增序列化方式前需要评估安全边界和版本兼容性，不能对不可信数据直接使用 JDK 原生反序列化。

### 2.9 Java SPI（ServiceLoader）

注册中心、序列化器等组件通过接口加 SPI 实现扩展：

- 核心模块只依赖接口，不依赖 Etcd 客户端的实现类型；
- 默认提供 Etcd 注册中心实现；
- 用户可通过新增实现类和 SPI 配置文件替换实现；
- 更换实现不需要修改消费方代理和提供方服务端代码。

这是本项目“可扩展”要求的基础，不只是代码结构上的建议。

### 2.10 SLF4J + Logback

日志使用 SLF4J API 和 Logback 实现，通常由 Spring Boot 自动带入。日志需要包含：

- 时间、级别、`requestId`；
- 服务名、方法名、提供者地址；
- 调用耗时和错误码；
- 注册中心连接、租约续期、节点变化和优雅停机事件。

默认不记录请求参数、返回值、凭证和证书。日志输出到 stdout/stderr，由运行平台采集。

### 2.11 测试技术栈

测试使用：

- JUnit 5：测试框架；
- AssertJ：断言；
- Mockito：必要时模拟依赖；
- Spring Boot Test：启动应用上下文；
- Testcontainers（可选）：用容器启动 Etcd，进行注册中心集成测试。

测试范围至少覆盖协议编解码、代理调用、重载方法、超时异常、注册发现、缓存更新、负载均衡、优雅停机和故障恢复。

## 3. Maven 依赖基线

> 版本原则上由 Spring Boot BOM 和父 POM 统一管理，避免各模块随意指定不同版本。

| 模块 | 关键依赖 | 说明 |
| --- | --- | --- |
| `rpc-common` | JDK 自带能力 | 请求/响应模型、异常、常量、服务节点模型、序列化和注册中心接口 |
| `rpc-core` | `io.vertx:vertx-core`、`com.fasterxml.jackson.core:jackson-databind`、SLF4J API | 代理、服务端、协议编解码、序列化、负载均衡、本地缓存 |
| `rpc-registry-etcd` | `io.etcd:jetcd-core` | Etcd 注册中心实现，通过 SPI 加载 |
| `rpc-spring-boot-starter` | `spring-boot-autoconfigure`、`spring-boot-configuration-processor`（可选） | 自动配置、配置绑定和生命周期管理 |
| `rpc-reference-provider` | `rpc-spring-boot-starter` | 可独立部署的参考 provider 应用 |
| `rpc-reference-consumer` | `rpc-spring-boot-starter`、`spring-boot-starter-web`（需要 HTTP 测试入口时） | 可独立部署的参考 consumer 应用 |
| 测试模块 | `spring-boot-starter-test`、Testcontainers（可选） | 单元测试、集成测试和故障演练 |

说明：

- JDK 动态代理和 Java SPI 是 JDK 自带能力，不增加额外依赖；
- SLF4J + Logback 通常由 Spring Boot 依赖传递引入，不需要在业务模块重复声明；
- Jackson 不一定通过 Web Starter 引入，非 Web 应用需要显式引入 `jackson-databind` 或相应 Starter；
- Netty 由 Vert.x 传递引入，不单独作为业务依赖。

## 4. 可部署与运维技术

以下技术不是 RPC 调用链路的必需依赖，但属于可部署、可运维基线：

| 能力 | 技术 | 是否必需 |
| --- | --- | --- |
| 健康检查 | Spring Boot Actuator | 首版可部署基线需要；用于 liveness/readiness |
| 运行指标 | Micrometer | 首版可部署基线需要；可对接 Prometheus |
| 指标采集与展示 | Prometheus + Grafana | 可选，视监控平台而定 |
| 容器化 | Docker | 可选；虚拟机可直接使用 JAR + systemd |
| 进程管理 | systemd | 可选；虚拟机部署时推荐 |
| 集成测试环境 | Testcontainers / Docker Compose | 可选，用于本地和 CI 验证 |
| 持续集成 | GitHub Actions、GitLab CI 或 Jenkins | 可选，但提交可部署代码时推荐 |
| 容器编排 | Kubernetes | 可选；两台机器部署时不要求 |

**两台机器部署关系**：

```text
机器 A（192.168.1.10）：Etcd + provider
机器 B（192.168.1.20）：consumer
```

- 不需要第三台机器，也不需要额外的中间网关；
- Etcd 只保存服务地址，不转发 RPC 请求；
- 机器 B 需要能够访问机器 A 的 Etcd 客户端端口（如 2379）和 provider RPC 端口（如 9000）；
- 单节点 Etcd 和单个 provider 足以完成跨机器调用，但不具备主机级高可用；
- Kubernetes 不是两台机器部署的必要条件。

## 5. 版本建议

### 5.1 新项目基线

从零开始时，建议使用：

```text
JDK 17 LTS
Spring Boot 3.x
Vert.x 4.x
Etcd 3.5.x
JUnit 5
```

如果项目周期从 2024 年开始，Spring Boot 3.x 与 JDK 17 的组合是较稳妥的基线。具体小版本以 Spring Boot 的依赖管理为准，不在各模块中随意指定互相冲突的版本。

### 5.2 已有代码的兼容原则

如果现有工程已经基于以下版本，就不要为了“统一版本”强行迁移：

- JDK 8/11 + Spring Boot 2.7；
- Spring Boot 2.7 的自动配置注册方式为 `spring.factories`；
- Spring Boot 3.x 的自动配置注册方式为 `AutoConfiguration.imports`。

应保持 JDK、Spring Boot、Vert.x、Jetcd 和测试框架的版本相互兼容。如果只是继续完善现有项目，优先沿用现有版本；如果是新写项目，再按 5.1 节的基线选择。

### 5.3 依赖管理原则

- 使用 Spring Boot BOM 或父 POM 管理依赖版本；
- 不直接覆盖被 BOM 管理的核心依赖版本，除非有明确兼容性理由；
- 不在多个模块中重复声明不同版本的同一依赖；
- 不把 Etcd 服务端依赖打入应用 JAR，应用只使用 Jetcd 客户端；
- 不把 Kubernetes、Docker 或监控组件强绑到 RPC 核心模块。

## 6. 不需要引入的技术

本项目不需要：

- **Nacos、ZooKeeper、Consul**：注册中心已经选定 Etcd，另有 SPI 作为替换扩展点；
- **Spring Cloud OpenFeign / Ribbon**：这会绕过本项目要实现的 RPC 调用、负载均衡和服务发现机制；
- **Redis**：服务节点缓存使用消费方本地对象缓存，不需要分布式缓存；
- **消息队列**：当前 RPC 采用同步请求-响应调用模型，不需要 MQ；
- **数据库**：RPC 框架本身不依赖数据库；参考业务实现如果需要存储，再单独引入；
- **Nginx**：当前场景是内部服务间 RPC 调用，不需要额外的 HTTP 网关或反向代理；
- **直接使用 Netty API**：由 Vert.x 封装网络传输，除非后续有明确性能或定制需求；
- **Kubernetes**：可以作为后续部署方式，但不是运行本项目的必要条件。

## 7. 总结

本项目的最小技术栈可以归纳为：

> **Java 17 + Maven + Spring Boot Starter + Vert.x TCP + Etcd/Jetcd + JDK 动态代理 + Jackson + Java SPI + JUnit 5。**

在这条核心链路之上，再加上 Actuator/Micrometer、容器化和测试/CI 能力，即可满足首版可部署版本的运维要求。两台机器即可完成“机器 A 部署 Etcd 和 provider、机器 B 作为 consumer 调用”的验证，不需要第三台机器；是否增加 Etcd 集群和多个 provider 属于可用性目标，不改变这套技术栈的核心组成。
