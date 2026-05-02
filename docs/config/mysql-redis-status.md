# MySQL / Redis 当前配置状态

## 当前结论

当前项目还没有真正连接 MySQL 和 Redis。

现状如下：

- `application.yaml` 只有应用名，没有 `spring.datasource` 配置。
- `pom.xml` 有 `mysql-connector-j`，但没有 JDBC/JPA/MyBatis 这类数据访问 Starter。
- `pom.xml` 没有 Redis Starter。
- 因此应用启动时不会主动连接 MySQL，也不会主动连接 Redis。
- 浏览器里的 `404 Not Found` 不是数据库连接失败，而是对应业务接口之前还没有 Controller。

## 已临时补齐的能力

为了让 API Workbench 可以立刻测试，我已经补了 Phase 1 Mock API。

这些接口现在返回模拟数据，不依赖 MySQL/Redis：

- `/api/v1/interview-templates`
- `/api/v1/interview-sessions`
- `/api/v1/interview-sessions/{sessionId}/start`
- `/api/v1/interview-sessions/{sessionId}/pause`
- `/api/v1/interview-sessions/{sessionId}/resume`
- `/api/v1/interview-sessions/{sessionId}/messages`
- `/api/v1/interview-sessions/{sessionId}/ai-follow-up`
- `/api/v1/interview-sessions/{sessionId}/end`
- `/api/v1/interview-sessions/{sessionId}`
- `/api/v1/candidates/{candidateId}/interview-sessions`
- `/api/v1/interview-sessions/{sessionId}/report`
- `/api/v1/speech/tts-voices`
- `/api/v1/ai/llm-providers`

## 后续接入 MySQL 需要的信息

请准备这些参数：

```text
MYSQL_HOST=127.0.0.1
MYSQL_PORT=3306
MYSQL_DATABASE=ai_interview
MYSQL_USERNAME=root
MYSQL_PASSWORD=你的密码
```

建议后续配置成环境变量，不要把真实密码写死到仓库。

## 后续接入 Redis 需要的信息

请准备这些参数：

```text
REDIS_HOST=127.0.0.1
REDIS_PORT=6379
REDIS_PASSWORD=如果没有密码则留空
REDIS_DATABASE=0
```

## CTO 建议

下一步建议按这个顺序推进：

1. 先确认 MySQL 和 Redis 地址、账号、密码。
2. 引入数据库访问层依赖。
3. 使用 `docs/database/phase1-core-schema.sql` 初始化表结构。
4. 把 Mock API 从模拟数据切换成 Service + Repository。
5. Redis 先用于会话临时状态、限流、Provider 调用缓存，不要过早承载核心事实数据。

核心事实数据仍然应该落 MySQL：

- 面试会话
- 面试消息
- 模板题库
- 评分报告
- 用户偏好
