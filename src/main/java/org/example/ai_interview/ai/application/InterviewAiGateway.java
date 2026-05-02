package org.example.ai_interview.ai.application;

import reactor.core.publisher.Flux;

/*
 * 面试 AI 网关。
 *
 * CTO 视角：
 * 面试域和报告域只依赖这个抽象，不依赖 Spring AI 或 OpenAI 的底层细节。
 */
public interface InterviewAiGateway {

    /*
     * 生成追问。
     *
     * @param context 追问上下文
     * @return 追问文本
     */
    String generateFollowUp(FollowUpGenerationContext context);

    /*
     * 流式生成追问。
     *
     * @param context 追问上下文
     * @return 文本分片流
     */
    Flux<String> streamFollowUp(FollowUpGenerationContext context);

    /*
     * 生成结构化报告。
     *
     * @param context 报告上下文
     * @return 结构化报告
     */
    StructuredInterviewReport generateReport(ReportGenerationContext context);
}
