# Phase 1 Core 接口文档

## 1. 文档说明

本文档是 Phase 1 Core 的接口契约，目标是方便你后续用 Postman、Apifox、curl 或前端页面直接测试。

当前后端接口已经按本文档的路径和统一响应结构落地。
其中数据库、Redis、会话消息链路已接真实环境；`ai-follow-up` 和 `report` 已切入真实 AI 调用链路，但真实调用仍依赖 `OPENAI_API_KEY` 环境变量。

## 2. 基础配置

```text
Base URL: http://localhost:8080
Content-Type: application/json
Charset: UTF-8
```

统一响应结构：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {}
}
```

统一错误结构：

```json
{
  "code": "INTERVIEW_SESSION_INVALID_STATUS",
  "message": "当前面试状态不允许执行该操作",
  "data": null
}
```

## 3. 状态枚举

面试会话状态：

```text
CREATED      已创建，尚未开始
IN_PROGRESS 进行中，可以写入问答消息
PAUSED       已暂停，可以恢复
ENDED        已结束，进入归档态
```

消息说话人：

```text
AI_INTERVIEWER AI 面试官
CANDIDATE      候选人
SYSTEM         系统事件
```

## 4. 创建面试会话

```http
POST /api/v1/interview-sessions
```

请求体：

```json
{
  "candidateId": "candidate-001",
  "templateId": "template-java-backend-mid",
  "config": {
    "llmProviderCode": "openai",
    "modelName": "gpt-4.1-mini",
    "voiceCode": "zh-CN-female-001",
    "asrMode": "REALTIME",
    "followUpStyle": "BALANCED",
    "speechRate": 1.0,
    "locale": "zh-CN"
  }
}
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {
    "sessionId": "session-20260421-000001",
    "candidateId": "candidate-001",
    "templateId": "template-java-backend-mid",
    "status": "CREATED",
    "createdAt": "2026-04-21T10:30:00Z"
  }
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/v1/interview-sessions" `
  -ContentType "application/json" `
  -Body '{
    "candidateId": "candidate-001",
    "templateId": "template-java-backend-mid",
    "config": {
      "llmProviderCode": "openai",
      "modelName": "gpt-4.1-mini",
      "voiceCode": "zh-CN-female-001",
      "asrMode": "REALTIME",
      "followUpStyle": "BALANCED",
      "speechRate": 1.0,
      "locale": "zh-CN"
    }
  }'
```

## 5. 开始面试

```http
POST /api/v1/interview-sessions/{sessionId}/start
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {
    "sessionId": "session-20260421-000001",
    "status": "IN_PROGRESS",
    "startedAt": "2026-04-21T10:31:00Z"
  }
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/v1/interview-sessions/session-20260421-000001/start"
```

## 6. 暂停面试

```http
POST /api/v1/interview-sessions/{sessionId}/pause
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {
    "sessionId": "session-20260421-000001",
    "status": "PAUSED",
    "pausedAt": "2026-04-21T10:35:00Z"
  }
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/v1/interview-sessions/session-20260421-000001/pause"
```

## 7. 恢复面试

```http
POST /api/v1/interview-sessions/{sessionId}/resume
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {
    "sessionId": "session-20260421-000001",
    "status": "IN_PROGRESS",
    "resumedAt": "2026-04-21T10:36:00Z"
  }
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/v1/interview-sessions/session-20260421-000001/resume"
```

## 8. 发送候选人回答

```http
POST /api/v1/interview-sessions/{sessionId}/messages
```

请求体：

```json
{
  "speaker": "CANDIDATE",
  "content": "我通常会先通过慢查询日志定位 SQL，再结合 EXPLAIN 分析索引命中情况。",
  "clientMessageId": "client-msg-001"
}
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {
    "messageId": "msg-20260421-000001",
    "sessionId": "session-20260421-000001",
    "sequenceNo": 1,
    "speaker": "CANDIDATE",
    "content": "我通常会先通过慢查询日志定位 SQL，再结合 EXPLAIN 分析索引命中情况。",
    "createdAt": "2026-04-21T10:37:00Z"
  }
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/v1/interview-sessions/session-20260421-000001/messages" `
  -ContentType "application/json" `
  -Body '{
    "speaker": "CANDIDATE",
    "content": "我通常会先通过慢查询日志定位 SQL，再结合 EXPLAIN 分析索引命中情况。",
    "clientMessageId": "client-msg-001"
  }'
```

## 9. 触发 AI 追问

```http
POST /api/v1/interview-sessions/{sessionId}/ai-follow-up
```

请求体：

```json
{
  "lastCandidateMessageId": "msg-20260421-000001",
  "followUpStyle": "BALANCED"
}
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {
    "messageId": "msg-20260421-000002",
    "sessionId": "session-20260421-000001",
    "sequenceNo": 2,
    "speaker": "AI_INTERVIEWER",
    "content": "如果这个 SQL 已经命中了索引，但查询仍然很慢，你下一步会怎么排查？",
    "providerTraceId": "trace-openai-001",
    "latencyMs": 820,
    "createdAt": "2026-04-21T10:37:05Z"
  }
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/v1/interview-sessions/session-20260421-000001/ai-follow-up" `
  -ContentType "application/json" `
  -Body '{
    "lastCandidateMessageId": "msg-20260421-000001",
    "followUpStyle": "BALANCED"
  }'
```

## 10. 结束面试

```http
POST /api/v1/interview-sessions/{sessionId}/end
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {
    "sessionId": "session-20260421-000001",
    "status": "ENDED",
    "endedAt": "2026-04-21T10:50:00Z"
  }
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/v1/interview-sessions/session-20260421-000001/end"
```

## 11. 查询面试详情

```http
GET /api/v1/interview-sessions/{sessionId}
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {
    "sessionId": "session-20260421-000001",
    "candidateId": "candidate-001",
    "templateId": "template-java-backend-mid",
    "status": "ENDED",
    "createdAt": "2026-04-21T10:30:00Z",
    "startedAt": "2026-04-21T10:31:00Z",
    "endedAt": "2026-04-21T10:50:00Z",
    "messages": [
      {
        "messageId": "msg-20260421-000001",
        "sequenceNo": 1,
        "speaker": "CANDIDATE",
        "content": "我通常会先通过慢查询日志定位 SQL，再结合 EXPLAIN 分析索引命中情况。",
        "createdAt": "2026-04-21T10:37:00Z"
      },
      {
        "messageId": "msg-20260421-000002",
        "sequenceNo": 2,
        "speaker": "AI_INTERVIEWER",
        "content": "如果这个 SQL 已经命中了索引，但查询仍然很慢，你下一步会怎么排查？",
        "createdAt": "2026-04-21T10:37:05Z"
      }
    ]
  }
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Get `
  -Uri "http://localhost:8080/api/v1/interview-sessions/session-20260421-000001"
```

## 12. 查询候选人历史记录

```http
GET /api/v1/candidates/{candidateId}/interview-sessions?page=1&pageSize=10
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {
    "page": 1,
    "pageSize": 10,
    "total": 1,
    "items": [
      {
        "sessionId": "session-20260421-000001",
        "templateId": "template-java-backend-mid",
        "templateName": "Java 后端中级面试",
        "status": "ENDED",
        "overallScore": 82.5,
        "overallLevel": "GOOD",
        "createdAt": "2026-04-21T10:30:00Z",
        "endedAt": "2026-04-21T10:50:00Z"
      }
    ]
  }
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Get `
  -Uri "http://localhost:8080/api/v1/candidates/candidate-001/interview-sessions?page=1&pageSize=10"
```

## 13. 生成面试报告

```http
POST /api/v1/interview-sessions/{sessionId}/report
```

请求体：

```json
{
  "forceRegenerate": false,
  "reportFormat": "MARKDOWN"
}
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {
    "reportId": "report-20260421-000001",
    "sessionId": "session-20260421-000001",
    "overallScore": 82.5,
    "overallLevel": "GOOD",
    "summary": "候选人具备较好的问题定位意识，能够说明慢查询排查路径。",
    "scoreItems": [
      {
        "dimensionCode": "database",
        "dimensionName": "数据库能力",
        "score": 85.0,
        "evidence": "回答中提到了慢查询日志、EXPLAIN 和索引命中分析。",
        "suggestion": "可以继续补充锁等待、缓存命中率和执行计划变化的排查方法。"
      },
      {
        "dimensionCode": "communication",
        "dimensionName": "表达能力",
        "score": 80.0,
        "evidence": "回答结构清晰，但缺少具体项目背景。",
        "suggestion": "建议使用 STAR 结构补充场景、行动和结果。"
      }
    ],
    "markdownReport": "# 面试报告\n\n## 总评\n候选人具备较好的问题定位意识。",
    "generatedAt": "2026-04-21T10:52:00Z"
  }
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/v1/interview-sessions/session-20260421-000001/report" `
  -ContentType "application/json" `
  -Body '{
    "forceRegenerate": false,
    "reportFormat": "MARKDOWN"
  }'
```

## 14. 查询面试报告

```http
GET /api/v1/interview-sessions/{sessionId}/report
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": {
    "reportId": "report-20260421-000001",
    "sessionId": "session-20260421-000001",
    "overallScore": 82.5,
    "overallLevel": "GOOD",
    "summary": "候选人具备较好的问题定位意识，能够说明慢查询排查路径。",
    "strengths": [
      "具备基础排查方法",
      "表达路径清晰"
    ],
    "weaknesses": [
      "缺少真实项目案例",
      "对锁等待和执行计划变化提及不足"
    ],
    "markdownReport": "# 面试报告\n\n## 总评\n候选人具备较好的问题定位意识。",
    "generatedAt": "2026-04-21T10:52:00Z"
  }
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Get `
  -Uri "http://localhost:8080/api/v1/interview-sessions/session-20260421-000001/report"
```

## 15. 查询模板列表

```http
GET /api/v1/interview-templates?jobRole=Java后端&seniorityLevel=mid
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": [
    {
      "templateId": "template-java-backend-mid",
      "templateName": "Java 后端中级面试",
      "jobRole": "Java后端",
      "seniorityLevel": "mid",
      "promptProfile": "default",
      "status": "ACTIVE"
    }
  ]
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Get `
  -Uri "http://localhost:8080/api/v1/interview-templates?jobRole=Java后端&seniorityLevel=mid"
```

## 16. 查询 TTS 音色列表

```http
GET /api/v1/speech/tts-voices?locale=zh-CN
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": [
    {
      "voiceCode": "zh-CN-female-001",
      "voiceName": "中文女声 1",
      "providerCode": "openai",
      "locale": "zh-CN",
      "gender": "FEMALE",
      "accent": "mainland",
      "sampleUrl": "https://example.com/voices/zh-CN-female-001.mp3",
      "enabled": true
    }
  ]
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Get `
  -Uri "http://localhost:8080/api/v1/speech/tts-voices?locale=zh-CN"
```

## 17. 查询 LLM Provider 列表

```http
GET /api/v1/ai/llm-providers
```

响应体：

```json
{
  "code": "SUCCESS",
  "message": "success",
  "data": [
    {
      "providerCode": "openai",
      "providerName": "OpenAI",
      "defaultModel": "gpt-4.1-mini",
      "enabled": true,
      "priority": 100
    },
    {
      "providerCode": "deepseek",
      "providerName": "DeepSeek",
      "defaultModel": "deepseek-chat",
      "enabled": true,
      "priority": 200
    }
  ]
}
```

PowerShell 测试：

```powershell
Invoke-RestMethod `
  -Method Get `
  -Uri "http://localhost:8080/api/v1/ai/llm-providers"
```

## 18. 推荐测试顺序

建议你后续实现接口后，按这个顺序测试：

1. 查询模板列表。
2. 查询 Provider 列表。
3. 查询 TTS 音色列表。
4. 创建面试会话。
5. 开始面试。
6. 发送候选人回答。
7. 触发 AI 追问。
8. 暂停面试。
9. 恢复面试。
10. 结束面试。
11. 生成面试报告。
12. 查询面试详情。
13. 查询历史记录。
14. 查询面试报告。

## 19. 常见错误码

```text
SUCCESS                         成功
BAD_REQUEST                     请求参数错误
INTERVIEW_SESSION_NOT_FOUND      面试会话不存在
INTERVIEW_SESSION_INVALID_STATUS 当前状态不允许执行该操作
INTERVIEW_TEMPLATE_NOT_FOUND     面试模板不存在
INTERVIEW_REPORT_NOT_FOUND       面试报告不存在
LLM_PROVIDER_UNAVAILABLE         LLM Provider 不可用
TTS_VOICE_NOT_FOUND              TTS 音色不存在
INTERNAL_ERROR                   系统内部错误
```

## 20. CTO 备注

这份接口文档刻意保持 Phase 1 边界，不提前加入企业组织、权限、审计和运营后台写接口。

原因是面试主链路必须先稳定，否则后台配置再丰富，也没有稳定的业务事实可以运营。
