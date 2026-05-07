# Phase 1 Core Design

## 产品定位

Phase 1 的目标不是一次性完成完整企业平台，而是先把 AI 面试产品的主链路跑通：

- 候选人可以创建并开始一次模拟面试。
- 系统可以记录 AI 提问、候选人回答和系统事件。
- 会话可以暂停、恢复和结束。
- 会话结束后可以生成结构化评分和 Markdown 报告。
- 历史记录可以按候选人维度查询。
- LLM Provider、TTS 音色、追问风格和语速配置具备扩展入口。

## CTO 架构原则

第一阶段采用“核心稳定，外围可替换”的策略：

- `InterviewSession` 是核心聚合根，负责状态机和消息写入规则。
- `interview_messages` 是事实表，所有报告、评分、复盘和审计都从消息事实推导。
- `interview_templates` 保存岗位、年限、题目策略和 Prompt 组装入口。
- `llm_provider_configs` 和 `tts_voice_catalog` 只保存配置目录，不在第一阶段强绑定具体供应商 SDK。
- `interview_reports` 和 `score_items` 分离，既支持详情页，也支持后续数据分析。

## 后端分层建议

```text
org.example.ai_interview
├── common             # 通用模块：API 响应、安全、拦截器、异常处理
│   ├── api            # 统一 API 响应结构
│   ├── config         # 多租户、数据权限、MyBatis 配置
│   ├── security       # JWT 认证、Security 配置
│   ├── annotation     # 数据脱敏、数据权限注解
│   └── error          # 全局异常处理
├── interview          # 面试核心模块
│   ├── domain         # 面试状态机、消息、领域规则
│   ├── application    # 创建会话、推进问答、结束并生成报告
│   ├── infrastructure # 数据库、缓存、Provider 网关适配
│   ├── config         # 会话配置管理
│   └── interfaces     # REST API / SSE 流式接口
├── question           # 题库模块
│   ├── domain         # 题库、标签、模板策略
│   ├── application    # 抽题、模板解析、标签管理
│   └── interfaces     # 题库和模板管理接口
├── ai                 # AI 应用模块
│   ├── domain         # Provider 配置、Prompt 配置实体
│   ├── application    # Provider 目录、模型路由、调用编排
│   ├── infrastructure # OpenAI/DeepSeek/Gemini 适配层
│   └── interfaces     # Provider 和 Prompt 配置管理接口
├── speech             # 语音交互模块
│   ├── application    # ASR/TTS 配置和能力抽象
│   ├── asr            # 语音识别（ASR）网关
│   ├── tts            # 语音合成（TTS）网关
│   └── interfaces     # 音色目录与语音配置接口
├── report             # 报表模块
│   ├── application    # 评分、总结、Markdown 报告生成
│   └── interfaces     # 报告生成与查询接口
├── knowledge          # 知识库模块（RAG）
│   ├── domain         # 知识文档、切片实体
│   ├── application    # 知识检索、文档导入、RAG 增强
│   ├── infrastructure # Elasticsearch 向量存储
│   └── interfaces     # 知识管理和搜索接口
├── auth               # 认证模块
│   ├── domain         # 用户实体
│   ├── application    # 登录、注册、Token 管理
│   └── interfaces     # 认证接口
├── tenant             # 多租户模块
│   ├── domain         # 租户、配置、用户关系实体
│   ├── application    # 租户管理、访问控制、配置管理
│   └── interfaces     # 租户管理接口
├── rbac               # 权限管理模块
│   ├── domain         # 角色、权限、菜单、关联实体
│   ├── application    # 角色/权限/菜单 CRUD
│   └── interfaces     # 权限管理接口
├── enterprise         # 企业模块
│   ├── domain         # 组织实体
│   ├── application    # 组织管理
│   └── interfaces     # 组织管理接口
├── recording          # 录制模块
│   ├── domain         # 录制实体
│   ├── application    # 录制上传、查询、删除（接入 MinIO）
│   └── interfaces     # 录制管理接口
├── notification       # 通知模块
│   ├── domain         # 通知实体
│   ├── application    # 邮件/站内信发送（接入 SMTP）
│   ├── infrastructure # 邮件网关实现
│   └── interfaces     # 通知管理接口
├── audit              # 审计模块
│   ├── domain         # 审计日志实体
│   ├── application    # 审计记录
│   └── interfaces     # 审计查询接口
├── analytics          # 数据分析模块
│   └── interfaces     # 仪表盘数据接口
├── prompt             # Prompt 模板模块
│   ├── domain         # 模板实体
│   ├── application    # 模板 CRUD、变量渲染
│   └── interfaces     # 模板管理接口
├── export             # 导出模块
│   ├── application    # PDF/Excel 导出
│   ├── itext          # iText PDF 导出实现
│   └── interfaces     # 导出接口
├── storage            # 存储模块
│   └── minio          # MinIO 对象存储服务
├── user               # 用户模块
│   ├── application    # 用户管理
│   ├── preference     # 用户偏好管理
│   └── interfaces     # 用户管理接口
└── docs               # API 文档控制器
```

## 核心状态机

```text
CREATED -> IN_PROGRESS -> PAUSED -> IN_PROGRESS -> ENDED
CREATED -> IN_PROGRESS -> ENDED
```

关键约束：

- `CREATED` 表示已创建但尚未真正开始。
- `IN_PROGRESS` 才允许追加候选人回答和 AI 追问。
- `PAUSED` 不允许推进普通问答，但可以恢复。
- `ENDED` 是归档态，不允许继续追加普通业务消息。

## 数据模型关系

```text
users
  └── interview_sessions
        ├── interview_session_configs
        ├── interview_messages
        └── interview_reports
              └── score_items

interview_templates
  └── interview_sessions

question_banks
  ├── question_tag_relations
  └── interview_messages

question_tags
  └── question_tag_relations
```

## Phase 1 交付边界

本阶段应该优先实现：

- 面试会话状态机。
- 会话消息记录。
- 基础题库与模板结构。
- Provider 配置抽象。
- TTS 音色目录和用户偏好。
- 结构化评分与 Markdown 报告表结构。
- 最近记录和完整历史页所需的数据基础。

本阶段暂不展开：

- 企业组织架构。
- 多租户权限矩阵。
- 审计日志中心。
- 数据分析看板。
- 简历/JD 自动联动。
- 音视频归档。

## 当前代码落点

已落地的核心领域代码：

- `src/main/java/org/example/ai_interview/common/api/ApiResponse.java` — 统一响应
- `src/main/java/org/example/ai_interview/common/security/SecurityConfiguration.java` — 安全配置
- `src/main/java/org/example/ai_interview/interview/domain/InterviewSession.java` — 面试状态机
- `src/main/java/org/example/ai_interview/interview/application/InterviewSessionApplicationService.java` — 面试业务
- `src/main/java/org/example/ai_interview/interview/interfaces/InterviewSessionController.java` — 面试接口
- `src/main/java/org/example/ai_interview/question/application/InterviewTemplateApplicationService.java` — 模板管理
- `src/main/java/org/example/ai_interview/question/application/QuestionTagApplicationService.java` — 标签管理
- `src/main/java/org/example/ai_interview/question/interfaces/QuestionTagController.java` — 标签接口
- `src/main/java/org/example/ai_interview/ai/application/ProviderRoutingInterviewAiGateway.java` — Provider 路由
- `src/main/java/org/example/ai_interview/ai/infrastructure/OpenAiChatGateway.java` — OpenAI 适配
- `src/main/java/org/example/ai_interview/ai/infrastructure/GeminiProviderChatGateway.java` — Gemini 适配
- `src/main/java/org/example/ai_interview/knowledge/application/KnowledgeApplicationService.java` — RAG 知识检索
- `src/main/java/org/example/ai_interview/speech/asr/OpenAiAsrGateway.java` — ASR 识别
- `src/main/java/org/example/ai_interview/speech/tts/OpenAiTtsGateway.java` — TTS 合成
- `src/main/java/org/example/ai_interview/report/application/InterviewReportApplicationService.java` — 报告生成
- `src/main/java/org/example/ai_interview/recording/application/RecordingApplicationService.java` — 录制管理（MinIO）
- `src/main/java/org/example/ai_interview/notification/application/NotificationApplicationService.java` — 通知管理（SMTP）
- `src/main/java/org/example/ai_interview/tenant/application/TenantApplicationService.java` — 多租户管理
- `src/main/java/org/example/ai_interview/rbac/application/RoleApplicationService.java` — RBAC 权限
- `src/main/java/org/example/ai_interview/storage/minio/MinioService.java` — MinIO 存储
- `src/main/java/org/example/ai_interview/user/preference/application/UserPreferenceApplicationService.java` — 用户偏好
- `src/main/java/org/example/ai_interview/export/application/ExportApplicationService.java` — 导出服务

已落地的测试：

- `src/test/java/org/example/ai_interview/interview/domain/InterviewSessionTest.java`
- `src/test/java/org/example/ai_interview/interfaces/Phase1ApiContractTest.java`
- `src/test/java/org/example/ai_interview/docs/ApiDocsControllerTest.java`
- `src/test/java/org/example/ai_interview/ai/application/ProviderRoutingInterviewAiGatewayTest.java`
- `src/test/java/org/example/ai_interview/knowledge/application/KnowledgeApplicationServiceTenantRagTest.java`
- `src/test/java/org/example/ai_interview/tenant/application/TenantApplicationServiceTest.java`
- `src/test/java/org/example/ai_interview/rbac/application/MenuApplicationServiceTest.java`

已落地的表结构：

- `docs/database/phase1-core-schema.sql`（30 张表，覆盖全部已实现模块）

## 当前实现边界

当前所有核心模块已完成真实持久化实现，接入 MySQL + MyBatis-Plus。

各模块数据流方向：

- `interview.application` → `interview.infrastructure`，读写 `interview_sessions`、`interview_messages`、`interview_session_configs`。
- `question.application` → `question.infrastructure`，读写 `interview_templates`、`question_banks`、`question_tags`、`question_tag_relations`。
- `ai.application` → `ai.infrastructure`，读取 `llm_provider_configs`、`prompt_configs`，执行 Provider 路由（支持 OpenAI/DeepSeek/Gemini）。
- `speech.application` → `speech.infrastructure`，读取 `tts_voice_catalog`，接入 OpenAI TTS/ASR。
- `report.application` → `report.infrastructure`，读写 `interview_reports`、`score_items`。
- `knowledge.application` → `knowledge.infrastructure`，读写 `embedding_documents`、`knowledge_chunks`，接入 Elasticsearch 向量检索（RAG）。
- `recording.application` → `recording.infrastructure` + `storage.minio`，录制文件上传到 MinIO 对象存储。
- `notification.application` → `notification.infrastructure`，接入 SMTP 邮件发送（通过 `EmailGateway` 抽象）。
- `tenant.application` → `tenant.infrastructure`，读写 `tenants`、`tenant_configs`、`tenant_user_rel`。
- `rbac.application` → `rbac.infrastructure`，读写 `sys_roles`、`sys_permissions`、`sys_menus` 及关联表。
- `audit.application` → `audit.infrastructure`，记录 `audit_logs` 审计日志。
- `user.preference.application` → `user.preference.infrastructure`，读写 `user_preferences` 用户偏好。
- `export.application` → `ExportGateway`（iText 实现），支持 PDF/Excel 导出。

## 注释规范

你要求“逐行的代码注释块”，第一阶段建议采用两层注释：

- 类级注释说明这个类为什么存在，以及它在企业级架构中的位置。
- 字段和方法注释说明业务含义、扩展边界和后续演进方向。
- 对关键业务判断使用行内注释解释原因，避免只写“做了什么”。

这类注释适合早期架构搭建和团队 onboarding。等产品稳定后，可以逐步减少显而易见的注释，保留领域规则、边界和风险说明。
