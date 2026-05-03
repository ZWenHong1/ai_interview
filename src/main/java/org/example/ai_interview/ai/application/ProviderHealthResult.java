package org.example.ai_interview.ai.application;

import org.example.ai_interview.common.error.BusinessException;

/*
 * Provider 健康检查结果。
 *
 * CTO 视角：
 * 路由层需要区分“可调用”和“应跳过”，
 * 同时在最终失败时保留最有价值的业务异常信息。
 */
public record ProviderHealthResult(
        boolean healthy,
        String message,
        BusinessException businessException
) {

    /*
     * 构造健康结果。
     *
     * @return 健康结果
     */
    public static ProviderHealthResult available() {
        /* 健康状态不携带异常。 */
        return new ProviderHealthResult(true, "healthy", null);
    }

    /*
     * 构造非健康结果。
     *
     * @param message 状态说明
     * @return 非健康结果
     */
    public static ProviderHealthResult unhealthy(String message) {
        /* 仅记录状态原因，不附带业务异常。 */
        return new ProviderHealthResult(false, message, null);
    }

    /*
     * 构造带业务异常的非健康结果。
     *
     * @param message 状态说明
     * @param businessException 业务异常
     * @return 非健康结果
     */
    public static ProviderHealthResult unhealthy(String message, BusinessException businessException) {
        /* 用于把明确的错误信息回传给最终调用方。 */
        return new ProviderHealthResult(false, message, businessException);
    }
}
