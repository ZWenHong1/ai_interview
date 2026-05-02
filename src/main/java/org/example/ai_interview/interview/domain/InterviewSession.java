package org.example.ai_interview.interview.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/*
 * 面试会话聚合根。
 *
 * CTO 视角：
 * 这个类承载“面试是否能继续推进”的核心规则。
 * Controller、数据库、LLM、语音能力都不应该绕过它直接改状态或追加消息。
 */
public final class InterviewSession {

    /*
     * 会话唯一标识。
     *
     * 说明：
     * 第一阶段使用 UUID，优先保证跨服务、跨数据库迁移时的唯一性。
     */
    private final String id;

    /*
     * 候选人用户标识。
     *
     * 说明：
     * 这里先用 String 解耦用户系统；Phase 2/3 接入 Auth 后再映射真实 user_id。
     */
    private final String candidateId;

    /*
     * 面试模板标识。
     *
     * 说明：
     * 会话必须知道自己来自哪个模板，方便复盘题目策略和 Prompt 版本。
     */
    private final String templateId;

    /*
     * 会话创建时间。
     *
     * 说明：
     * 用于历史记录排序、运营统计和 SLA 分析。
     */
    private final Instant createdAt;

    /*
     * 当前会话状态。
     *
     * 说明：
     * 状态是业务闸门，所有状态变更必须通过本聚合的方法完成。
     */
    private InterviewSessionStatus status;

    /*
     * 会话消息列表。
     *
     * 说明：
     * 保持内存顺序即对话顺序；持久化时可用 sequence_no 固化这个顺序。
     */
    private final List<InterviewMessage> messages;

    /*
     * 私有构造方法。
     *
     * 说明：
     * 外部只能通过 create 工厂创建，确保聚合初始状态一致。
     */
    private InterviewSession(String id, String candidateId, String templateId, Instant createdAt) {
        /* 保存已经生成好的会话 ID。 */
        this.id = id;

        /* 保存候选人 ID，用于后续历史记录和权限过滤。 */
        this.candidateId = candidateId;

        /* 保存模板 ID，用于后续复盘面试策略。 */
        this.templateId = templateId;

        /* 保存创建时间，用于排序和统计。 */
        this.createdAt = createdAt;

        /* 新会话必须从 CREATED 开始，不能直接进入进行中。 */
        this.status = InterviewSessionStatus.CREATED;

        /* 初始化可变列表，聚合内部负责控制写入。 */
        this.messages = new ArrayList<>();
    }

    /*
     * 创建面试会话。
     *
     * @param candidateId 候选人 ID
     * @param templateId 面试模板 ID
     * @return 初始状态为 CREATED 的会话
     */
    public static InterviewSession create(String candidateId, String templateId) {
        /* 校验候选人 ID，避免创建无法归属的历史记录。 */
        requireText(candidateId, "candidateId");

        /* 校验模板 ID，避免面试会话缺少题目策略来源。 */
        requireText(templateId, "templateId");

        /* 创建聚合根，并把 ID 与时间戳固定下来。 */
        return new InterviewSession(
                /* 使用 UUID 作为会话主键，减少早期分布式扩展成本。 */
                UUID.randomUUID().toString(),
                /* 保存调用方传入的候选人 ID。 */
                candidateId,
                /* 保存调用方传入的模板 ID。 */
                templateId,
                /* 记录服务端创建时间。 */
                Instant.now()
        );
    }

    /*
     * 开始面试。
     *
     * 说明：
     * 只有 CREATED 或 PAUSED 状态可以进入 IN_PROGRESS。
     */
    public void start() {
        /* 如果已经结束，不能重新开始，否则会破坏报告归档语义。 */
        if (status == InterviewSessionStatus.ENDED) {
            /* 使用状态异常表达当前业务流程不允许该动作。 */
            throw new IllegalStateException("ended session cannot be restarted");
        }

        /* 将会话推进到进行中，允许后续写入候选人和 AI 消息。 */
        this.status = InterviewSessionStatus.IN_PROGRESS;
    }

    /*
     * 暂停面试。
     *
     * 说明：
     * 暂停只允许发生在进行中状态，避免 CREATED 直接暂停造成流程不清晰。
     */
    public void pause() {
        /* 校验当前状态必须是进行中。 */
        requireStatus(InterviewSessionStatus.IN_PROGRESS);

        /* 将会话切换为暂停态，后续可以通过 start 恢复。 */
        this.status = InterviewSessionStatus.PAUSED;
    }

    /*
     * 结束面试。
     *
     * 说明：
     * 结束后会话进入归档状态，不再接受普通业务消息。
     */
    public void end() {
        /* 如果已经结束，重复结束没有业务意义。 */
        if (status == InterviewSessionStatus.ENDED) {
            /* 抛出异常，让调用方显式处理重复提交。 */
            throw new IllegalStateException("session is already ended");
        }

        /* 将状态切换为结束态，保护历史记录和报告的一致性。 */
        this.status = InterviewSessionStatus.ENDED;
    }

    /*
     * 追加面试消息。
     *
     * @param speaker 消息说话人
     * @param content 消息正文
     */
    public void appendMessage(InterviewSpeaker speaker, String content) {
        /* 结束后的会话不允许继续写入，避免报告生成后又出现新增回答。 */
        if (status == InterviewSessionStatus.ENDED) {
            /* 明确提示调用方当前会话已经归档。 */
            throw new IllegalStateException("ended session cannot accept new messages");
        }

        /* 只有进行中才允许追加普通问答消息，暂停态不推进对话。 */
        requireStatus(InterviewSessionStatus.IN_PROGRESS);

        /* 创建结构化消息，并由聚合内部维护顺序。 */
        messages.add(InterviewMessage.create(speaker, content));
    }

    /*
     * 获取会话 ID。
     *
     * @return 会话唯一标识
     */
    public String id() {
        /* 返回只读 ID。 */
        return id;
    }

    /*
     * 获取候选人 ID。
     *
     * @return 候选人用户标识
     */
    public String candidateId() {
        /* 返回候选人 ID。 */
        return candidateId;
    }

    /*
     * 获取模板 ID。
     *
     * @return 面试模板标识
     */
    public String templateId() {
        /* 返回模板 ID。 */
        return templateId;
    }

    /*
     * 获取创建时间。
     *
     * @return 会话创建时间
     */
    public Instant createdAt() {
        /* 返回创建时间。 */
        return createdAt;
    }

    /*
     * 获取当前状态。
     *
     * @return 当前会话状态
     */
    public InterviewSessionStatus status() {
        /* 返回当前状态。 */
        return status;
    }

    /*
     * 获取消息快照。
     *
     * @return 不可变消息列表
     */
    public List<InterviewMessage> messages() {
        /* 返回不可变视图，避免外部绕过聚合根直接修改消息。 */
        return Collections.unmodifiableList(messages);
    }

    /*
     * 校验当前状态。
     *
     * @param expected 期望状态
     */
    private void requireStatus(InterviewSessionStatus expected) {
        /* 对比当前状态和期望状态。 */
        if (status != expected) {
            /* 抛出清晰错误，方便接口层转换为业务错误码。 */
            throw new IllegalStateException("session status must be " + expected + ", but was " + status);
        }
    }

    /*
     * 校验文本字段。
     *
     * @param value 字段值
     * @param fieldName 字段名称
     */
    private static void requireText(String value, String fieldName) {
        /* 校验字段不能为 null。 */
        Objects.requireNonNull(value, fieldName + " must not be null");

        /* 校验字段不能是空白字符串。 */
        if (value.isBlank()) {
            /* 抛出参数异常，提示调用方修正输入。 */
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }
}
