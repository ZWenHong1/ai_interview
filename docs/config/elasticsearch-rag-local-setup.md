# Elasticsearch RAG 本地启动与验证

## 目标

这份文档用于在本地或测试环境快速启动一个单节点 Elasticsearch，
然后把 AI 面试平台的 RAG 能力切到真实向量检索模式。

当前项目约定：

- 业务主数据继续存 MySQL
- 向量索引存 Elasticsearch
- RAG 关闭时主链路仍可正常运行
- RAG 开启后，知识增强会接入 follow-up 和 report

## 1. 启动 Elasticsearch

仓库根目录已经提供：

- `docker-compose.elasticsearch.yml`

执行命令：

```powershell
docker compose -f docker-compose.elasticsearch.yml up -d
```

查看状态：

```powershell
docker compose -f docker-compose.elasticsearch.yml ps
```

健康检查：

```powershell
curl http://127.0.0.1:9200
```

预期返回中应包含：

- `cluster_name`
- `version`
- `tagline`

## 2. 打开 RAG 配置

建议把本地 `.env` 至少调整为：

```dotenv
ELASTICSEARCH_URIS=http://127.0.0.1:9200
ELASTICSEARCH_USERNAME=
ELASTICSEARCH_PASSWORD=

RAG_ENABLED=true
RAG_KNOWLEDGE_INDEX=ai-interview-knowledge-index
RAG_INITIALIZE_SCHEMA=true
SPRING_AI_VECTORSTORE_TYPE=elasticsearch
```

说明：

- `RAG_ENABLED=true`：开启知识增强主链路
- `RAG_INITIALIZE_SCHEMA=true`：首次启动时允许 Spring AI 初始化索引
- `SPRING_AI_VECTORSTORE_TYPE=elasticsearch`：显式声明使用 ES VectorStore

首次建索引完成后，建议把：

```dotenv
RAG_INITIALIZE_SCHEMA=false
```

避免每次启动都尝试初始化。

## 3. 启动应用

使用你当前 Maven 环境：

```powershell
& 'C:\工具\apache-maven-3.9.9\bin\mvn.cmd' spring-boot:run
```

如果只想看健康状态：

```powershell
curl http://127.0.0.1:8080/actuator/health
```

当 `RAG_ENABLED=true` 且 Elasticsearch 已启动时，`elasticsearch` 组件应该是 `UP`。

## 4. 导入真实知识文档

当前知识文档导入接口支持这些关键字段：

- `documentCode`
- `documentType`
- `title`
- `sourceUri`
- `templateCode`
- `jobRole`
- `tags`
- `content`

### 4.1 导入 Java 后端追问知识

```powershell
$body = @'
{
  "documentCode": "kb-java-backend-followup-001",
  "documentType": "KNOWLEDGE",
  "title": "Java 后端慢查询追问知识",
  "sourceUri": "local://knowledge/java-backend-followup-001",
  "templateCode": "template-java-backend-mid",
  "jobRole": "Java后端",
  "tags": ["followup", "mid", "mysql", "performance"],
  "content": "当候选人提到慢查询时，应优先追问执行计划、回表、索引选择性、锁等待、连接池和缓存击穿等因素。若索引命中但仍慢，需要继续追问是否存在大量回表、排序、临时表、范围扫描或统计信息不准确。"
}
'@

Invoke-RestMethod `
  -Method Post `
  -Uri http://127.0.0.1:8080/api/v1/admin/knowledge/documents `
  -ContentType 'application/json' `
  -Body $body
```

### 4.2 导入 Java 后端报告知识

```powershell
$body = @'
{
  "documentCode": "kb-java-backend-report-001",
  "documentType": "KNOWLEDGE",
  "title": "Java 后端报告评分知识",
  "sourceUri": "local://knowledge/java-backend-report-001",
  "templateCode": "template-java-backend-mid",
  "jobRole": "Java后端",
  "tags": ["report", "mid", "mysql", "evaluation"],
  "content": "生成技术面试报告时，需要同时关注问题分析、表达结构、性能诊断深度、故障定位路径和改进建议。若候选人能主动覆盖慢日志、执行计划、索引、锁和缓存，则问题分析维度可判定为较强。"
}
'@

Invoke-RestMethod `
  -Method Post `
  -Uri http://127.0.0.1:8080/api/v1/admin/knowledge/documents `
  -ContentType 'application/json' `
  -Body $body
```

## 5. 验证后台检索过滤

### 5.1 按模板 + 岗位 + 标签检索追问知识

```powershell
$body = @'
{
  "query": "慢查询 索引 回表 执行计划",
  "topK": 5,
  "templateCode": "template-java-backend-mid",
  "jobRole": "Java后端",
  "tags": ["followup", "mid"]
}
'@

Invoke-RestMethod `
  -Method Post `
  -Uri http://127.0.0.1:8080/api/v1/admin/knowledge/search `
  -ContentType 'application/json' `
  -Body $body
```

预期：

- 命中 `kb-java-backend-followup-001`
- 不应命中只带 `report` 标签的文档

### 5.2 按模板 + 岗位 + 标签检索报告知识

```powershell
$body = @'
{
  "query": "性能诊断 报告 评分 建议",
  "topK": 5,
  "templateCode": "template-java-backend-mid",
  "jobRole": "Java后端",
  "tags": ["report", "mid"]
}
'@

Invoke-RestMethod `
  -Method Post `
  -Uri http://127.0.0.1:8080/api/v1/admin/knowledge/search `
  -ContentType 'application/json' `
  -Body $body
```

预期：

- 命中 `kb-java-backend-report-001`
- 不应命中只带 `followup` 标签的文档

## 6. 验证主链路知识增强

### 6.1 AI 追问链路

接口：

```text
POST /api/v1/interview-sessions/{sessionId}/ai-follow-up
```

当前实现会自动带上：

- `templateCode`
- `jobRole`
- 标签 `followup`
- 当前级别标签，例如 `mid` / `p6`

可通过应用日志确认：

- `rag.augmentation.hit`
- `ai.route.start`
- `ai.route.success`

### 6.2 报告链路

接口：

```text
POST /api/v1/interview-sessions/{sessionId}/report
```

当前实现会自动带上：

- `templateCode`
- `jobRole`
- 标签 `report`
- 当前级别标签，例如 `mid` / `p6`

日志中可确认：

- `rag.augmentation.hit`

## 7. 当前边界

当前已经支持：

- 文档真实入 MySQL
- Chunk 元数据真实入 MySQL
- 向量真实入 Elasticsearch
- 后台检索支持模板 / 岗位 / 标签过滤
- 主链路 follow-up / report 自动按源过滤知识增强

当前还没做：

- 更复杂的 ES 原生 metadata filter 下推
- 多知识源优先级排序
- 标签运营后台
- 导入任务批处理 / 文件上传式知识导入

## 8. 建议的下一步

完成本地验证后，建议继续做：

1. 文档文件上传导入
2. 标签体系标准化
3. 主链路内部 DTO / VO 纯化
4. 知识命中日志落库和召回评估面板
