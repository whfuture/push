# AGENTS.md

## 作用范围
本说明适用于整个仓库（`D:\dc\push`）。

## 项目概览
这是一个基于 Java 8 + Spring Boot 的多模块消息中心项目，采用 DDD 分层实现。

模块说明：
- `message-domain`：领域模型、领域服务、领域事件、仓储接口。
- `message-application`：用例编排与应用服务。
- `message-infrastructure`：仓储实现、MQ/缓存/数据库适配器、调度器。
- `message-api`：REST 控制器、DTO、参数校验、异常映射。
- `message-starter`：启动装配、配置文件、建表脚本。

## 技术约束
- Java：`8`
- Spring Boot：`2.7.18`
- 构建工具：Maven（多模块）
- 所有代码需保持 Java 8 兼容（不要使用 Java 9+ 语法或 API）。

## 常用命令
在仓库根目录执行：

```bash
mvn test
mvn -pl message-starter -am package -DskipTests
java -jar message-starter/target/message-starter-1.0.0-SNAPSHOT.jar
java -jar message-starter/target/message-starter-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod
```

生产环境建表脚本：
- `message-starter/src/main/resources/db/schema-prod.sql`

## 架构规则
### 1) 模块依赖矩阵（必须遵守）
- 允许依赖：
  - `message-api -> message-application`
  - `message-application -> message-domain`
  - `message-infrastructure -> message-domain`
  - `message-infrastructure -> message-application`（用于消费应用层端口/用例编排）
  - `message-starter -> message-api + message-infrastructure`（统一装配）
- 禁止依赖：
  - `message-domain` 依赖任何其他业务模块
  - `message-application` 反向依赖 `message-api` 或 `message-infrastructure`
  - `message-api` 直接依赖 `message-domain`（应通过 application 暴露能力）

### 2) 分层职责边界
- `domain`：
  - 放业务不变量、状态机、领域事件、仓储/服务端口接口。
  - 不放 Spring 注解、Controller、Mapper、Entity、Redis/Kafka/MyBatis 细节。
- `application`：
  - 负责用例编排（事务边界、调用顺序、权限/校验编排、事件发布触发）。
  - 只依赖 domain 抽象，不写具体数据库/消息中间件实现代码。
- `infrastructure`：
  - 实现 domain/application 端口（Repository、Publisher、Cache、RateLimiter 等）。
  - 管理外部系统适配（MySQL/Redis/Kafka/Firebase）与技术细节。
  - 不新增业务规则分支；业务判断应回到 domain。
- `api`：
  - 只做协议转换（HTTP <-> Command/Response）、参数校验、异常码映射。
  - 不直接操作仓储，不在 Controller 写业务流程。
- `starter`：
  - 只做启动与 Bean 装配、Profile 选择、配置聚合。
  - 不承载业务逻辑。

### 3) 端口与适配器（Hexagonal）约束
- 在 `domain` 定义端口接口（如 `MessageRepository`、`DispatchEventPublisher`）。
- 在 `infrastructure` 提供实现（如 MyBatis/Redis/Kafka 版本）。
- 在 `application` 只面向端口编排，禁止感知实现类型。
- 新增外部集成时，优先“新增适配器实现”，不要改动既有领域规则。

### 4) 事务、事件与一致性规则
- 单聚合内状态变更优先在领域对象内完成，并同步产出领域事件。
- 跨系统投递采用现有 Outbox 链路，避免直接在事务中依赖外部 MQ 成功。
- “写库 + 发消息”场景应保持可恢复（幂等键、重试、失败可追踪）。
- Scheduler/Consumer 触发的流程必须保证幂等，重复消费不能破坏状态正确性。

### 5) 对象模型与转换边界
- `api` 使用 DTO；`domain` 使用聚合/值对象；`infrastructure` 使用持久化 Entity。
- DTO/Entity 不得渗透到 domain 层。
- 对象转换放在边界层完成（Controller 或 Repository Adapter），不要在 domain 混用。

### 6) 新功能落点规则（实操）
新增一个业务能力时，按顺序落地：
1. 在 `domain` 增加/修改聚合行为、不变量、事件与端口抽象。
2. 在 `application` 增加 Command/UseCase 编排。
3. 在 `infrastructure` 实现端口并接入外部系统。
4. 在 `api` 暴露接口与请求响应模型。
5. 在 `starter` 完成装配与配置。

### 7) 明确禁止项
- 禁止在 `Controller` 中直接调用 MyBatis Mapper/Redis Template。
- 禁止在 `infrastructure` 中通过 `if/else` 扩散核心业务规则。
- 禁止在 `domain` 中使用 `@Component/@Service/@Repository` 等 Spring 注解。
- 禁止为图省事绕开 application 直接从 api 调 domain 仓储。

## 编码规范
- 遵循现有包命名：`com.future.message`。
- 优先使用小而清晰、命名明确的方法。
- 在 `message-application` 中复用已有 command/query DTO 模式。
- 在 `message-api` 中复用 `ApiResponse` 与现有异常处理风格。
- 扩展功能时保持当前事件驱动链路（`DomainEvent`、Outbox、分发事件）一致。

## 测试规范
- 领域层测试放在 `message-domain/src/test/java`。
- 变更后需补充或调整行为测试，重点覆盖：
  - 状态流转（`PENDING/SENT/FAILED/READ/...`）
  - 领域事件是否正确发出
  - 非法状态与参数校验路径
- 提交前至少运行受影响模块的 Maven 测试。

## 变更检查清单
任务完成前请确认：
1. 已对受影响模块执行构建或测试。
2. 未引入跨层依赖违规。
3. 若非明确要求，公共 API 需保持向后兼容。
4. 若接口或启动方式变化，已同步更新文档或示例。
