
# 开发规范指南

为保证代码质量、可维护性、安全性与可扩展性，请在开发过程中严格遵循以下规范。

## 一、技术栈要求

- **开发语言**：Java 17
- **开发工具**：Maven
- **主框架**：Spring Boot 3.5.7
- **核心依赖与中间件**：
  - **ORM框架**：MyBatis-Plus 3.5.12
  - **数据库**：MySQL
  - **缓存**：Redis
  - **搜索引擎**：Elasticsearch
  - **AI能力**：Spring AI 1.0.0 (OpenAI Integration)
  - **API文档**：SpringDoc OpenAPI 2.8.17
  - **JWT认证**：JJWT 0.12.7
  - **WebFlux**：Spring Boot WebFlux

## 二、项目结构规范

### 1. 工作目录
- **操作系统**：Windows 11
- **工作区路径**：`C:\java_code\ai_interview`

### 2. 目录结构
```text
ai_interview
├── docs/                          # 文档目录
│   ├── api/                       # API文档
│   ├── architecture/              # 架构文档
│   ├── config/                    # 配置说明文档
│   └── database/                  # 数据库文档
└── src/
    ├── main/
    │   ├── java/org/example/ai_interview/
    │   │   ├── ai/                # AI应用模块
    │   │   │   ├── application/
    │   │   │   ├── domain/
    │   │   │   ├── infrastructure/mapper/
    │   │   │   └── interfaces/dto/
    │   │   ├── analytics/         # 统计分析模块
    │   │   ├── audit/             # 审计日志模块
    │   │   ├── auth/              # 认证授权模块
    │   │   ├── common/            # 通用模块
    │   │   │   ├── api/           # 通用API响应封装
    │   │   │   ├── config/        # 通用配置
    │   │   │   ├── dto/           # 通用DTO
    │   │   │   ├── error/         # 通用异常处理
    │   │   │   ├── security/      # 安全工具类
    │   │   │   └── util/          # 通用工具类
    │   │   ├── enterprise/        # 企业级功能模块
    │   │   ├── history/           # 历史记录模块
    │   │   ├── interview/         # 面试核心模块
    │   │   ├── knowledge/         # 知识库模块
    │   │   ├── question/          # 题库模块
    │   │   ├── rbac/              # 权限管理模块
    │   │   ├── report/            # 报表模块
    │   │   ├── speech/            # 语音交互模块
    │   │   └── user/              # 用户模块
    │   │       ├── application/
    │   │       └── interfaces/dto/
    │   └── resources/
    │       ├── static/api-docs/
    │       └── templates/
    └── test/
        └── java/org/example/ai_interview/
```

## 三、分层架构规范

| 层级        | 职责说明                         | 开发约束与注意事项                                               |
|-------------|----------------------------------|----------------------------------------------------------------|
| **Controller** | 处理 HTTP 请求与响应，定义 API 接口 | 不得直接访问数据库，必须通过 Service 层调用；推荐使用 WebFlux 或 REST Controller |
| **Service**    | 实现业务逻辑、事务管理与数据校验   | 必须通过 Mapper 层访问数据库；返回 DTO 而非 Entity（除非必要） |
| **Mapper**     | 数据库访问与持久化操作             | 继承 MyBatis-Plus `BaseMapper`；使用 `@Mapper` 注解标记           |
| **Entity**     | 映射数据库表结构                   | 不得直接返回给前端（需转换为 DTO）；包名统一为模块名/domain 或 infrastructure/domain |
| **DTO**        | 数据传输对象                       | 用于 Controller 与 Service 之间传递数据；区分 VO、DTO、Query 等 |

## 四、依赖规范总结

1. **MyBatis-Plus 使用规范**：
   - 使用 `IService` 和 `ServiceImpl` 基类，避免重复编写 CRUD 代码。
   - 在 Mapper 接口上使用 `@Mapper` 注解。
   - 复杂查询使用 XML 映射文件或注解 SQL（`@Select`, `@Update` 等）。

2. **数据库配置规范**：
   - 数据库连接信息（URL, Username, Password）必须配置在 `application.yaml` 中，并使用环境变量覆盖（如 `${MYSQL_HOST}`）。
   - 时区配置统一为 `Asia/Shanghai`。
   - 字符编码统一为 `UTF-8`。

3. **Redis 配置规范**：
   - 服务间通信或缓存数据建议使用 Redis 存储。
   - 配置 Redis 连接信息（Host, Port, Password）。

4. **Elasticsearch 配置规范**：
   - 用于 AI RAG（检索增强生成）的知识库索引配置。
   - 确保索引名称与配置文件 (`ai-interview-knowledge-index`) 保持一致。

5. **Spring AI 配置规范**：
   - OpenAI API Key 必须通过环境变量 `OPENAI_API_KEY` 配置。
   - 支持流式响应，配置超时时间 (`stream-timeout-seconds`)。

## 五、安全与性能规范

### 输入校验
- 使用 `@Valid` 与 JSR-303 校验注解（如 `@NotBlank`, `@Size` 等）。
- 注意：Spring Boot 3.x 中校验注解位于 `jakarta.validation.constraints.*`。

### 事务管理
- `@Transactional` 注解仅用于 **Service 层**方法。
- 避免在循环中频繁提交事务，影响性能。

### JWT 认证
- Token 签名密钥配置在 `application.yaml` (`jwt-secret`)。
- Access Token 有效期配置在 `application.yaml` (`access-token-minutes`)。

## 六、代码风格规范

### 命名规范

| 类型       | 命名方式             | 示例                  |
|------------|----------------------|-----------------------|
| 类名       | UpperCamelCase       | `UserServiceImpl`     |
| 方法/变量  | lowerCamelCase       | `saveUser()`          |
| 常量       | UPPER_SNAKE_CASE     | `MAX_LOGIN_ATTEMPTS`  |
| Mapper     | XXMapper             | `UserMapper`          |
| Entity     | XXEntity / XX         | `User`                |

### 注释规范
- **代码作者**：代码编写人标识为 `author:17161`。
- **注释语言**：所有类、方法、字段的注释请使用 **中文** 编写。

### 类型命名规范（阿里巴巴风格）
| 后缀 | 用途说明                     | 示例         |
|------|------------------------------|--------------|
| DTO  | 数据传输对象                 | `UserDTO`    |
| DO   | 数据库实体对象               | `UserDO`     |
| BO   | 业务逻辑封装对象             | `UserBO`     |
| VO   | 视图展示对象                 | `UserVO`     |
| Query| 查询参数封装对象             | `UserQuery`  |
| Req  | 请求参数封装对象             | `UserReq`    |
| Resp | 响应参数封装对象             | `UserResp`   |

### 实体类简化工具
- 使用 Lombok 注解替代手动编写 getter/setter/构造方法：
  - `@Data`
  - `@NoArgsConstructor`
  - `@AllArgsConstructor`

## 七、扩展性与日志规范

### 接口优先原则
- 所有业务逻辑通过接口定义（如 `UserService`），具体实现放在对应包下的 `impl` 子包中（如 `UserServiceImpl`）。

### 日志记录
- 使用 `@Slf4j` 注解代替 `System.out.println`。

## 八、编码原则总结

| 原则       | 说明                                       |
|------------|--------------------------------------------|
| **SOLID**  | 高内聚、低耦合，增强可维护性与可扩展性     |
| **DRY**    | 避免重复代码，提高复用性                   |
| **KISS**   | 保持代码简洁易懂                           |
| **YAGNI**  | 不实现当前不需要的功能                     |
| **OWASP**  | 防范常见安全漏洞，如 SQL 注入、XSS 等      |
