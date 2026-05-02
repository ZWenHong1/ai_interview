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
├── common
│   └── api           # 统一 API 响应结构
├── interview
│   ├── domain        # 面试状态机、消息、领域规则
│   ├── application   # 创建会话、推进问答、结束并生成报告
│   ├── infrastructure# 数据库、Provider 网关、语音服务适配
│   └── interfaces    # REST API / SSE / WebSocket
├── question
│   ├── domain        # 题库、标签、模板策略
│   └── application   # 抽题、模板解析、题目命中
├── ai
│   ├── application   # Provider 目录、模型路由、调用编排
│   └── interfaces    # Provider 配置查询接口
├── speech
│   ├── application   # ASR/TTS 配置和能力抽象
│   └── interfaces    # 音色目录与语音配置接口
└── report
    ├── application   # 评分、总结、Markdown 报告生成
    └── interfaces    # 报告生成与查询接口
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

- `src/main/java/org/example/ai_interview/common/api/ApiResponse.java`
- `src/main/java/org/example/ai_interview/interview/domain/InterviewSession.java`
- `src/main/java/org/example/ai_interview/interview/domain/InterviewMessage.java`
- `src/main/java/org/example/ai_interview/interview/domain/InterviewSessionStatus.java`
- `src/main/java/org/example/ai_interview/interview/domain/InterviewSpeaker.java`
- `src/main/java/org/example/ai_interview/interview/application/InterviewSessionApplicationService.java`
- `src/main/java/org/example/ai_interview/interview/interfaces/InterviewSessionController.java`
- `src/main/java/org/example/ai_interview/question/application/InterviewTemplateApplicationService.java`
- `src/main/java/org/example/ai_interview/question/interfaces/InterviewTemplateController.java`
- `src/main/java/org/example/ai_interview/ai/application/LlmProviderApplicationService.java`
- `src/main/java/org/example/ai_interview/ai/interfaces/LlmProviderController.java`
- `src/main/java/org/example/ai_interview/speech/application/TtsVoiceApplicationService.java`
- `src/main/java/org/example/ai_interview/speech/interfaces/TtsVoiceController.java`
- `src/main/java/org/example/ai_interview/report/application/InterviewReportApplicationService.java`
- `src/main/java/org/example/ai_interview/report/interfaces/InterviewReportController.java`

已落地的测试：

- `src/test/java/org/example/ai_interview/interview/domain/InterviewSessionTest.java`
- `src/test/java/org/example/ai_interview/interfaces/Phase1ApiContractTest.java`
- `src/test/java/org/example/ai_interview/docs/ApiDocsControllerTest.java`

已落地的表结构：

- `docs/database/phase1-core-schema.sql`

## 当前实现边界

当前接口层已经按功能域拆分，但应用服务返回的是演示数据。

这不是最终持久化实现，目的是先让 API Workbench、接口路径、统一响应和前端联调链路符合企业化结构。

后续接 MySQL/Redis 时，替换方向如下：

- `interview.application` 调用 `interview.infrastructure`，读写 `interview_sessions`、`interview_messages`、`interview_session_configs`。
- `question.application` 调用 `question.infrastructure`，读写 `interview_templates`、`question_banks`、`question_tags`。
- `ai.application` 调用 `ai.infrastructure`，读取 `llm_provider_configs` 并执行 Provider 路由。
- `speech.application` 调用 `speech.infrastructure`，读取 `tts_voice_catalog` 和用户语音偏好。
- `report.application` 调用 `report.infrastructure`，读写 `interview_reports` 和 `score_items`。

## 注释规范

你要求“逐行的代码注释块”，第一阶段建议采用两层注释：

- 类级注释说明这个类为什么存在，以及它在企业级架构中的位置。
- 字段和方法注释说明业务含义、扩展边界和后续演进方向。
- 对关键业务判断使用行内注释解释原因，避免只写“做了什么”。

这类注释适合早期架构搭建和团队 onboarding。等产品稳定后，可以逐步减少显而易见的注释，保留领域规则、边界和风险说明。
