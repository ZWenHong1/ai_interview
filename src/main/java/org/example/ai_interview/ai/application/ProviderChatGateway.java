package org.example.ai_interview.ai.application;

import reactor.core.publisher.Flux;

/*
 * 单 Provider 聊天网关 SPI。
 *
 * CTO 视角：
 * 每个厂商只负责自己的协议适配，
 * 路由、重试、降级、日志都由上层统一编排。
 */
public interface ProviderChatGateway {

    /*
     * 当前网关是否支持指定 Provider。
     *
     * @param targetProviderCode Provider 编码
     * @return 是否支持
     */
    boolean supports(String targetProviderCode);

    /*
     * 检查当前 Provider 健康状态。
     *
     * @param providerRuntimeConfig Provider 运行时配置
     * @return 健康检查结果
     */
    ProviderHealthResult checkHealth(ProviderRuntimeConfig providerRuntimeConfig);

    /*
     * 生成追问。
     *
     * @param providerRuntimeConfig Provider 运行时配置
     * @param context 追问上下文
     * @return 追问文本
     */
    String generateFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context);

    /*
     * 流式生成追问。
     *
     * @param providerRuntimeConfig Provider 运行时配置
     * @param context 追问上下文
     * @return 文本流
     */
    Flux<String> streamFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context);

    /*
     * 生成结构化报告。
     *
     * @param providerRuntimeConfig Provider 运行时配置
     * @param context 报告上下文
     * @return 结构化报告
     */
    StructuredInterviewReport generateReport(ProviderRuntimeConfig providerRuntimeConfig, ReportGenerationContext context);
}
