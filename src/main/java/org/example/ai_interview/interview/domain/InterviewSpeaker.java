package org.example.ai_interview.interview.domain;

/*
 * 面试消息说话人。
 *
 * CTO 视角：
 * 消息来源必须结构化，不能只靠字符串判断。
 * 后续做审计、报表、语音回放、模型调用统计时，都依赖这个字段的稳定性。
 */
public enum InterviewSpeaker {

    /*
     * AI 面试官。
     *
     * 说明：
     * 代表由大模型、Prompt 模板或追问策略生成的提问内容。
     */
    AI_INTERVIEWER,

    /*
     * 候选人。
     *
     * 说明：
     * 代表候选人通过文本、语音 ASR 或其他输入方式产生的回答内容。
     */
    CANDIDATE,

    /*
     * 系统。
     *
     * 说明：
     * 代表状态切换、风险提示、运营配置命中等系统事件。
     */
    SYSTEM
}
