package org.example.ai_interview.interview.application;

import org.example.ai_interview.ai.application.FollowUpGenerationContext;
import org.example.ai_interview.ai.application.InterviewAiGateway;
import org.example.ai_interview.knowledge.application.KnowledgeApplicationService;
import org.example.ai_interview.knowledge.application.KnowledgeAugmentationQuery;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchResultItem;
import org.example.ai_interview.interview.infrastructure.InterviewMessageRepository;
import org.example.ai_interview.interview.infrastructure.InterviewSessionCacheRepository;
import org.example.ai_interview.interview.infrastructure.InterviewSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.codec.ServerSentEvent;
import org.example.ai_interview.interview.interfaces.dto.InterviewStreamEventResponse;
import reactor.core.publisher.Flux;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/*
 * 面试会话应用服务。
 *
 * CTO 视角：
 * Controller 只负责 HTTP 协议适配，真正的用例编排放在 application 层。
 * 当前返回演示数据；后续接入 MySQL 后，这里会调用 Repository 和领域聚合。
 */
@Service
public class InterviewSessionApplicationService {

    /*
     * 会话仓储。
     *
     * 说明：
     * 负责会话主记录和候选人主数据的持久化。
     */
    private final InterviewSessionRepository interviewSessionRepository;

    /*
     * 消息仓储。
     *
     * 说明：
     * 负责问答消息事实写入和查询。
     */
    private final InterviewMessageRepository interviewMessageRepository;

    /*
     * 会话缓存仓储。
     *
     * 说明：
     * 负责 Redis 中的会话状态缓存。
     */
    private final InterviewSessionCacheRepository interviewSessionCacheRepository;

    /*
     * 面试 AI 网关。
     *
     * 说明：
     * 负责真实追问生成，不让会话应用服务直接依赖 Spring AI。
     */
    private final InterviewAiGateway interviewAiGateway;

    /*
     * 知识增强服务。
     *
     * 说明：
     * 负责在追问前补充可选知识上下文；关闭 RAG 时会自动回空。
     */
    private final KnowledgeApplicationService knowledgeApplicationService;

    /*
     * 构造面试会话应用服务。
     *
     * @param interviewSessionRepository 会话仓储
     * @param interviewMessageRepository 消息仓储
     * @param interviewSessionCacheRepository 会话缓存仓储
     */
    public InterviewSessionApplicationService(
            InterviewSessionRepository interviewSessionRepository,
            InterviewMessageRepository interviewMessageRepository,
            InterviewSessionCacheRepository interviewSessionCacheRepository,
            InterviewAiGateway interviewAiGateway,
            KnowledgeApplicationService knowledgeApplicationService
    ) {
        /* 保存会话仓储依赖。 */
        this.interviewSessionRepository = interviewSessionRepository;

        /* 保存消息仓储依赖。 */
        this.interviewMessageRepository = interviewMessageRepository;

        /* 保存 Redis 缓存仓储依赖。 */
        this.interviewSessionCacheRepository = interviewSessionCacheRepository;

        /* 保存 AI 网关依赖。 */
        this.interviewAiGateway = interviewAiGateway;

        /* 保存知识增强服务依赖。 */
        this.knowledgeApplicationService = knowledgeApplicationService;
    }

    /*
     * 创建面试会话。
     *
     * @param request 创建请求
     * @return 会话创建结果
     */
    public Map<String, Object> createSession(Map<String, Object> request) {
        /* 读取候选人外部 ID，作为用户体系接入点。 */
        String candidateId = String.valueOf(request.getOrDefault("candidateId", "candidate-001"));

        /* 读取模板编码，作为模板目录的稳定引用。 */
        String templateId = String.valueOf(request.getOrDefault("templateId", "template-java-backend-mid"));

        /* 查询或创建候选人主数据。 */
        long candidatePk = interviewSessionRepository.findOrCreateCandidate(candidateId);

        /* 查询模板主键。 */
        long templatePk = interviewSessionRepository.findTemplateIdByCode(templateId);

        /* 生成对外可读的会话编号。 */
        String sessionNo = "session-" + System.currentTimeMillis();

        /* 写入 MySQL 会话主记录。 */
        interviewSessionRepository.createSession(sessionNo, candidatePk, templatePk);

        /* 将初始状态写入 Redis，便于前端后续快速获取会话状态。 */
        interviewSessionCacheRepository.cacheStatus(sessionNo, "CREATED");

        /* 返回真实落库后的会话结果。 */
        return Map.of(
                "sessionId", sessionNo,
                "candidateId", candidateId,
                "templateId", templateId,
                "status", "CREATED",
                "createdAt", Instant.now().toString()
        );
    }

    /*
     * 开始面试。
     *
     * @param sessionId 会话 ID
     * @return 状态变更结果
     */
    public Map<String, Object> startSession(String sessionId) {
        /* 将会话状态更新为进行中，并记录开始时间。 */
        interviewSessionRepository.updateSessionStatus(sessionId, "IN_PROGRESS", Instant.now(), null);

        /* 将状态同步写入 Redis。 */
        interviewSessionCacheRepository.cacheStatus(sessionId, "IN_PROGRESS");

        /* 返回状态变更结果。 */
        return Map.of(
                "sessionId", sessionId,
                "status", "IN_PROGRESS",
                "startedAt", Instant.now().toString()
        );
    }

    /*
     * 暂停面试。
     *
     * @param sessionId 会话 ID
     * @return 状态变更结果
     */
    public Map<String, Object> pauseSession(String sessionId) {
        /* 将会话状态更新为暂停；开始时间和结束时间保持不变。 */
        Map<String, Object> summary = interviewSessionRepository.findSessionSummary(sessionId).orElseThrow();
        interviewSessionRepository.updateSessionStatus(
                sessionId,
                "PAUSED",
                toInstant(summary.get("startedAt")),
                toInstant(summary.get("endedAt"))
        );

        /* 将状态同步写入 Redis。 */
        interviewSessionCacheRepository.cacheStatus(sessionId, "PAUSED");

        /* 返回状态变更结果。 */
        return Map.of(
                "sessionId", sessionId,
                "status", "PAUSED",
                "pausedAt", Instant.now().toString()
        );
    }

    /*
     * 恢复面试。
     *
     * @param sessionId 会话 ID
     * @return 状态变更结果
     */
    public Map<String, Object> resumeSession(String sessionId) {
        /* 恢复为进行中；沿用原 startedAt，结束时间清空。 */
        Map<String, Object> summary = interviewSessionRepository.findSessionSummary(sessionId).orElseThrow();
        interviewSessionRepository.updateSessionStatus(
                sessionId,
                "IN_PROGRESS",
                toInstant(summary.get("startedAt")),
                null
        );

        /* 将状态同步写入 Redis。 */
        interviewSessionCacheRepository.cacheStatus(sessionId, "IN_PROGRESS");

        /* 返回状态变更结果。 */
        return Map.of(
                "sessionId", sessionId,
                "status", "IN_PROGRESS",
                "resumedAt", Instant.now().toString()
        );
    }

    /*
     * 追加面试消息。
     *
     * @param sessionId 会话 ID
     * @param request 消息请求
     * @return 消息写入结果
     */
    public Map<String, Object> appendMessage(String sessionId, Map<String, Object> request) {
        /* 读取说话人；默认按候选人消息处理。 */
        String speaker = String.valueOf(request.getOrDefault("speaker", "CANDIDATE"));

        /* 读取消息正文，去掉前后空白。 */
        String content = String.valueOf(request.getOrDefault("content", "我会先定位问题，再给出解决方案。")).trim();

        /* 读取会话主键。 */
        long sessionPk = interviewMessageRepository.findSessionId(sessionId);

        /* 计算下一条消息序号。 */
        int sequenceNo = interviewMessageRepository.findNextSequenceNo(sessionPk);

        /* 生成消息编号。 */
        String messageNo = "msg-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

        /* 将消息写入 MySQL。 */
        interviewMessageRepository.insertMessage(messageNo, sessionPk, sequenceNo, speaker, content, null, null);

        /* 返回真实写入结果。 */
        return Map.of(
                "messageId", messageNo,
                "sessionId", sessionId,
                "sequenceNo", sequenceNo,
                "speaker", speaker,
                "content", content,
                "createdAt", Instant.now().toString()
        );
    }

    /*
     * 触发 AI 追问。
     *
     * @param sessionId 会话 ID
     * @return AI 追问消息
     */
    public Map<String, Object> createAiFollowUp(String sessionId) {
        /* 查询会话摘要，用于构造 AI 上下文。 */
        Map<String, Object> summary = interviewSessionRepository.findSessionSummary(sessionId).orElseThrow();

        /* 查询当前完整消息，再裁剪最近 6 条作为追问上下文。 */
        List<Map<String, Object>> allMessages = interviewMessageRepository.findMessagesBySessionNo(sessionId);
        List<Map<String, Object>> recentMessages = allMessages.size() > 6
                ? allMessages.subList(allMessages.size() - 6, allMessages.size())
                : allMessages;

        /* 读取会话主键。 */
        long sessionPk = interviewMessageRepository.findSessionId(sessionId);

        /* 计算下一条消息序号。 */
        int sequenceNo = interviewMessageRepository.findNextSequenceNo(sessionPk);

        /* 生成 AI 追问消息编号。 */
        String messageNo = "msg-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

        /* 检索与当前岗位和最近对话相关的知识片段。 */
        List<KnowledgeSearchResultItem> knowledgeItems = knowledgeApplicationService.searchForAugmentation(buildKnowledgeAugmentationQuery(
                String.valueOf(summary.get("templateId")),
                String.valueOf(summary.get("jobRole")),
                String.valueOf(summary.get("seniorityLevel")),
                String.valueOf(summary.get("templateName")),
                recentMessages,
                "followup"
        ));

        /* 调用 AI 网关生成真实追问。 */
        String content = interviewAiGateway.generateFollowUp(new FollowUpGenerationContext(
                sessionId,
                String.valueOf(summary.get("templateName")),
                String.valueOf(summary.get("jobRole")),
                String.valueOf(summary.get("seniorityLevel")),
                recentMessages,
                knowledgeItems
        ));

        /* 生成模型追踪 ID；当前项目暂无独立调用日志表，先在消息表中记录一次调用标识。 */
        String providerTraceId = "openai-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

        /* 将 AI 追问写入 MySQL。 */
        interviewMessageRepository.insertMessage(
                messageNo,
                sessionPk,
                sequenceNo,
                "AI_INTERVIEWER",
                content,
                providerTraceId,
                20
        );

        /* 返回真实写入结果。 */
        return Map.of(
                "messageId", messageNo,
                "sessionId", sessionId,
                "sequenceNo", sequenceNo,
                "speaker", "AI_INTERVIEWER",
                "content", content,
                "providerTraceId", providerTraceId,
                "latencyMs", 20,
                "createdAt", Instant.now().toString()
        );
    }

    /*
     * 流式处理面试消息。
     *
     * @param sessionId 会话 ID
     * @param content 候选人消息正文
     * @return SSE 事件流
     */
    public Flux<ServerSentEvent<InterviewStreamEventResponse>> streamInterviewMessage(String sessionId, String content) {
        /* 先把候选人消息按真实事实写入 MySQL。 */
        appendMessage(sessionId, Map.of("speaker", "CANDIDATE", "content", content));

        /* 查询会话摘要，用于构造 AI 上下文。 */
        Map<String, Object> summary = interviewSessionRepository.findSessionSummary(sessionId).orElseThrow();

        /* 查询当前完整消息，作为流式追问上下文。 */
        List<Map<String, Object>> allMessages = interviewMessageRepository.findMessagesBySessionNo(sessionId);
        List<Map<String, Object>> recentMessages = allMessages.size() > 6
                ? allMessages.subList(allMessages.size() - 6, allMessages.size())
                : allMessages;

        /* 读取会话主键和即将写入的 assistant 消息序号。 */
        long sessionPk = interviewMessageRepository.findSessionId(sessionId);
        int sequenceNo = interviewMessageRepository.findNextSequenceNo(sessionPk);
        String assistantMessageNo = "msg-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        String providerTraceId = "openai-stream-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        StringBuilder finalAnswerBuilder = new StringBuilder();
        AtomicBoolean persisted = new AtomicBoolean(false);

        /* 检索与当前流式追问相关的知识片段。 */
        List<KnowledgeSearchResultItem> knowledgeItems = knowledgeApplicationService.searchForAugmentation(buildKnowledgeAugmentationQuery(
                String.valueOf(summary.get("templateId")),
                String.valueOf(summary.get("jobRole")),
                String.valueOf(summary.get("seniorityLevel")),
                String.valueOf(summary.get("templateName")),
                recentMessages,
                "followup"
        ));

        /* thinking 事件先行发出，告诉前端模型已经进入分析阶段。 */
        Flux<ServerSentEvent<InterviewStreamEventResponse>> thinkingEvent = Flux.just(
                sseEvent("thinking", buildStreamEvent("thinking", sessionId, assistantMessageNo, sequenceNo, "模型正在分析候选人回答...", false))
        );

        /* answer 事件流来自真实 AI 网关。 */
        Flux<ServerSentEvent<InterviewStreamEventResponse>> answerEvents = interviewAiGateway.streamFollowUp(
                        new FollowUpGenerationContext(
                                sessionId,
                                String.valueOf(summary.get("templateName")),
                                String.valueOf(summary.get("jobRole")),
                                String.valueOf(summary.get("seniorityLevel")),
                                recentMessages,
                                knowledgeItems
                        )
                )
                .map(chunk -> {
                    finalAnswerBuilder.append(chunk);
                    return sseEvent("answer", buildStreamEvent("answer", sessionId, assistantMessageNo, sequenceNo, chunk, false));
                });

        /* done 事件在完整答案聚合后发出，并确保最终答案落库。 */
        Flux<ServerSentEvent<InterviewStreamEventResponse>> doneEvent = Flux.defer(() -> {
            String finalAnswer = finalAnswerBuilder.toString().trim();
            if (!persisted.get() && !finalAnswer.isBlank()) {
                interviewMessageRepository.insertMessage(
                        assistantMessageNo,
                        sessionPk,
                        sequenceNo,
                        "AI_INTERVIEWER",
                        finalAnswer,
                        providerTraceId,
                        20
                );
                persisted.set(true);
            }
            return Flux.just(
                    sseEvent("done", buildStreamEvent("done", sessionId, assistantMessageNo, sequenceNo, finalAnswer, true))
            );
        });

        /* 出错时转成 error 事件，避免前端只看到断流。 */
        return Flux.concat(thinkingEvent, answerEvents, doneEvent)
                .onErrorResume(exception -> Flux.just(
                        sseEvent("error", buildStreamEvent("error", sessionId, assistantMessageNo, sequenceNo, exception.getMessage(), true))
                ));
    }

    /*
     * 结束面试。
     *
     * @param sessionId 会话 ID
     * @return 状态变更结果
     */
    public Map<String, Object> endSession(String sessionId) {
        /* 读取当前摘要，保留 startedAt。 */
        Map<String, Object> summary = interviewSessionRepository.findSessionSummary(sessionId).orElseThrow();

        /* 将状态更新为结束，并记录结束时间。 */
        interviewSessionRepository.updateSessionStatus(
                sessionId,
                "ENDED",
                toInstant(summary.get("startedAt")),
                Instant.now()
        );

        /* 将状态同步写入 Redis。 */
        interviewSessionCacheRepository.cacheStatus(sessionId, "ENDED");

        /* 返回状态变更结果。 */
        return Map.of(
                "sessionId", sessionId,
                "status", "ENDED",
                "endedAt", Instant.now().toString()
        );
    }

    /*
     * 查询面试详情。
     *
     * @param sessionId 会话 ID
     * @return 会话详情
     */
    public Map<String, Object> sessionDetail(String sessionId) {
        /* 查询会话摘要。 */
        Map<String, Object> summary = new LinkedHashMap<>(interviewSessionRepository.findSessionSummary(sessionId).orElseThrow());

        /* 优先读取 Redis 缓存中的最新状态。 */
        String cachedStatus = interviewSessionCacheRepository.getCachedStatus(sessionId);
        if (cachedStatus != null && !cachedStatus.isBlank()) {
            summary.put("status", cachedStatus);
        }

        /* 查询会话消息列表。 */
        summary.put("messages", interviewMessageRepository.findMessagesBySessionNo(sessionId));

        /* 返回详情聚合结果。 */
        return summary;
    }

    /*
     * 查询候选人历史记录（分页）。
     *
     * @param candidateId 候选人 ID
     * @param page 页码（从 1 开始）
     * @param pageSize 每页大小
     * @return 历史记录分页结果
     */
    public Map<String, Object> candidateHistory(String candidateId, int page, int pageSize) {
        /* 计算偏移量。 */
        int offset = (page - 1) * pageSize;

        /* 查询候选人历史列表（分页）。 */
        List<Map<String, Object>> items = interviewSessionRepository.findCandidateHistory(candidateId, offset, pageSize);

        /* 查询总数。 */
        long total = interviewSessionRepository.countCandidateHistory(candidateId);

        /* 返回分页结构。 */
        return Map.of(
                "page", page,
                "pageSize", pageSize,
                "total", total,
                "items", items
        );
    }

    /*
     * 转换 JDBC 时间对象。
     *
     * @param value JDBC 查询结果中的时间字段
     * @return Instant 时间点
     */
    private Instant toInstant(Object value) {
        /* 空值直接返回 null，表示数据库列当前为空。 */
        if (value == null) {
            return null;
        }

        /* Spring JDBC 在 MySQL 下通常返回 java.sql.Timestamp。 */
        if (value instanceof java.sql.Timestamp timestamp) {
            return timestamp.toInstant();
        }

        /* 兜底按字符串解析。 */
        return Instant.parse(String.valueOf(value));
    }

    /*
     * 构造知识检索查询词。
     *
     * @param jobRole 岗位
     * @param seniorityLevel 级别
     * @param templateName 模板名
     * @param messages 对话消息
     * @return 检索查询词
     */
    private KnowledgeAugmentationQuery buildKnowledgeAugmentationQuery(
            String templateCode,
            String jobRole,
            String seniorityLevel,
            String templateName,
            List<Map<String, Object>> messages,
            String sceneTag
    ) {
        /* 把岗位、级别、模板和最近候选人回答拼成简洁查询串。 */
        String lastMessageContent = messages.isEmpty() ? "" : String.valueOf(messages.get(messages.size() - 1).get("content"));
        return new KnowledgeAugmentationQuery(
                (jobRole + " " + seniorityLevel + " " + templateName + " " + lastMessageContent).trim(),
                3,
                templateCode,
                jobRole,
                List.of(sceneTag, seniorityLevel == null ? "" : seniorityLevel.toLowerCase())
        );
    }

    /*
     * 构造流式事件 DTO。
     *
     * @param eventType 事件类型
     * @param sessionId 会话 ID
     * @param messageId 消息 ID
     * @param sequenceNo 序号
     * @param content 文本内容
     * @param done 是否完成
     * @return 事件 DTO
     */
    private InterviewStreamEventResponse buildStreamEvent(
            String eventType,
            String sessionId,
            String messageId,
            Integer sequenceNo,
            String content,
            Boolean done
    ) {
        InterviewStreamEventResponse response = new InterviewStreamEventResponse();
        response.setEventType(eventType);
        response.setSessionId(sessionId);
        response.setMessageId(messageId);
        response.setSequenceNo(sequenceNo);
        response.setContent(content);
        response.setDone(done);
        return response;
    }

    /*
     * 构造 SSE 事件。
     *
     * @param eventName 事件名
     * @param data 事件数据
     * @return SSE 事件
     */
    private ServerSentEvent<InterviewStreamEventResponse> sseEvent(String eventName, InterviewStreamEventResponse data) {
        return ServerSentEvent.<InterviewStreamEventResponse>builder()
                .event(eventName)
                .data(data)
                .build();
    }
}
