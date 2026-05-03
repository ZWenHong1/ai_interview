package org.example.ai_interview.ai.application;

import org.example.ai_interview.common.error.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/*
 * 多 Provider 路由网关。
 *
 * CTO 视角：
 * 面试域和报告域只依赖这一层，真正的多 Provider 策略、重试、降级、日志都在这里完成。
 */
@Primary
@Component
public class ProviderRoutingInterviewAiGateway implements InterviewAiGateway {

    /*
     * 日志记录器。
     *
     * 说明：
     * 统一记录路由开始、重试、降级、成功和失败，方便排障和运营审计。
     */
    private static final Logger log = LoggerFactory.getLogger(ProviderRoutingInterviewAiGateway.class);

    /*
     * Provider 配置解析器。
     *
     * 说明：
     * 负责把数据库配置和环境变量合并成运行时配置。
     */
    private final ProviderConfigResolver providerConfigResolver;

    /*
     * 单 Provider 网关列表。
     *
     * 说明：
     * 通过 SPI 方式解耦各厂商实现。
     */
    private final List<ProviderChatGateway> providerChatGateways;

    /*
     * 路由默认配置。
     *
     * 说明：
     * 数据库未配置时使用这里的默认值。
     */
    private final ProviderRoutingProperties providerRoutingProperties;

    /*
     * 构造多 Provider 路由网关。
     *
     * @param providerConfigResolver Provider 配置解析器
     * @param providerChatGateways 单 Provider 网关列表
     * @param providerRoutingProperties 路由默认配置
     */
    public ProviderRoutingInterviewAiGateway(
            ProviderConfigResolver providerConfigResolver,
            List<ProviderChatGateway> providerChatGateways,
            ProviderRoutingProperties providerRoutingProperties
    ) {
        /* 保存配置解析器依赖。 */
        this.providerConfigResolver = providerConfigResolver;

        /* 保存 Provider 网关列表。 */
        this.providerChatGateways = providerChatGateways;

        /* 保存路由默认配置。 */
        this.providerRoutingProperties = providerRoutingProperties;
    }

    /*
     * 生成追问。
     *
     * @param context 追问上下文
     * @return 追问文本
     */
    @Override
    public String generateFollowUp(FollowUpGenerationContext context) {
        /* 生成一次调用链路 ID，便于日志串联。 */
        String invocationId = newInvocationId("followup");

        /* 加载已启用 Provider 列表。 */
        List<ProviderRuntimeConfig> providerRuntimeConfigs = providerConfigResolver.resolveEnabledProviders();

        /* 依次按优先级尝试 Provider。 */
        BusinessException lastException = null;
        for (ProviderRuntimeConfig providerRuntimeConfig : providerRuntimeConfigs) {
            ProviderChatGateway providerChatGateway = findGateway(providerRuntimeConfig.providerCode());
            ProviderHealthResult healthResult = providerChatGateway.checkHealth(providerRuntimeConfig);

            /* 健康检查失败则直接跳过。 */
            if (!healthResult.healthy()) {
                log.warn("ai.route.skip invocationId={} provider={} reason={}",
                        invocationId, providerRuntimeConfig.providerCode(), healthResult.message());
                if (healthResult.businessException() != null && lastException == null) {
                    lastException = healthResult.businessException();
                }
                continue;
            }

            /* 在当前 Provider 内执行重试。 */
            int maxAttempts = normalizeMaxAttempts(providerRuntimeConfig);
            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                try {
                    log.info("ai.route.start invocationId={} provider={} attempt={} model={}",
                            invocationId, providerRuntimeConfig.providerCode(), attempt, providerRuntimeConfig.modelName());
                    String result = providerChatGateway.generateFollowUp(providerRuntimeConfig, context);
                    log.info("ai.route.success invocationId={} provider={} attempt={} chars={}",
                            invocationId, providerRuntimeConfig.providerCode(), attempt, result.length());
                    return result;
                } catch (BusinessException exception) {
                    if (lastException == null) {
                        lastException = exception;
                    }
                    log.warn("ai.route.failure invocationId={} provider={} attempt={} code={} message={}",
                            invocationId,
                            providerRuntimeConfig.providerCode(),
                            attempt,
                            exception.getCode(),
                            exception.getMessage());
                } catch (Exception exception) {
                    if (lastException == null) {
                        lastException = toUnavailableException(providerRuntimeConfig.providerCode(), exception);
                    }
                    log.warn("ai.route.failure invocationId={} provider={} attempt={} message={}",
                            invocationId,
                            providerRuntimeConfig.providerCode(),
                            attempt,
                            exception.getMessage());
                }
            }

            /* 当前 Provider 所有尝试都失败后，记录降级。 */
            log.warn("ai.route.fallback invocationId={} provider={} nextPriority={}",
                    invocationId, providerRuntimeConfig.providerCode(), providerRuntimeConfig.priority() + 1);
        }

        /* 所有 Provider 都失败时返回统一错误。 */
        throw lastException == null
                ? new BusinessException("LLM_PROVIDER_UNAVAILABLE", "当前没有可用的 LLM Provider", HttpStatus.SERVICE_UNAVAILABLE)
                : lastException;
    }

    /*
     * 流式生成追问。
     *
     * @param context 追问上下文
     * @return 文本分片流
     */
    @Override
    public Flux<String> streamFollowUp(FollowUpGenerationContext context) {
        /* 为流式链路生成独立调用 ID。 */
        String invocationId = newInvocationId("stream");

        /* 读取已启用 Provider 列表。 */
        List<ProviderRuntimeConfig> providerRuntimeConfigs = providerConfigResolver.resolveEnabledProviders();

        /* 递归尝试流式 Provider；仅在首个 chunk 之前允许降级。 */
        return streamFollowUp(providerRuntimeConfigs, 0, invocationId, context, null);
    }

    /*
     * 生成结构化报告。
     *
     * @param context 报告上下文
     * @return 结构化报告
     */
    @Override
    public StructuredInterviewReport generateReport(ReportGenerationContext context) {
        /* 生成调用链路 ID。 */
        String invocationId = newInvocationId("report");

        /* 加载 Provider 配置列表。 */
        List<ProviderRuntimeConfig> providerRuntimeConfigs = providerConfigResolver.resolveEnabledProviders();

        /* 依次尝试 Provider。 */
        BusinessException lastException = null;
        for (ProviderRuntimeConfig providerRuntimeConfig : providerRuntimeConfigs) {
            ProviderChatGateway providerChatGateway = findGateway(providerRuntimeConfig.providerCode());
            ProviderHealthResult healthResult = providerChatGateway.checkHealth(providerRuntimeConfig);

            /* 非健康 Provider 直接跳过。 */
            if (!healthResult.healthy()) {
                log.warn("ai.report.skip invocationId={} provider={} reason={}",
                        invocationId, providerRuntimeConfig.providerCode(), healthResult.message());
                if (healthResult.businessException() != null && lastException == null) {
                    lastException = healthResult.businessException();
                }
                continue;
            }

            /* 在单 Provider 内部执行重试。 */
            int maxAttempts = normalizeMaxAttempts(providerRuntimeConfig);
            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                try {
                    log.info("ai.report.start invocationId={} provider={} attempt={} model={}",
                            invocationId, providerRuntimeConfig.providerCode(), attempt, providerRuntimeConfig.modelName());
                    StructuredInterviewReport result = providerChatGateway.generateReport(providerRuntimeConfig, context);
                    log.info("ai.report.success invocationId={} provider={} attempt={} overallScore={}",
                            invocationId, providerRuntimeConfig.providerCode(), attempt, result.overallScore());
                    return result;
                } catch (BusinessException exception) {
                    if (lastException == null) {
                        lastException = exception;
                    }
                    log.warn("ai.report.failure invocationId={} provider={} attempt={} code={} message={}",
                            invocationId,
                            providerRuntimeConfig.providerCode(),
                            attempt,
                            exception.getCode(),
                            exception.getMessage());
                } catch (Exception exception) {
                    if (lastException == null) {
                        lastException = toUnavailableException(providerRuntimeConfig.providerCode(), exception);
                    }
                    log.warn("ai.report.failure invocationId={} provider={} attempt={} message={}",
                            invocationId,
                            providerRuntimeConfig.providerCode(),
                            attempt,
                            exception.getMessage());
                }
            }

            /* 当前 Provider 完整失败后记录降级。 */
            log.warn("ai.report.fallback invocationId={} provider={} nextPriority={}",
                    invocationId, providerRuntimeConfig.providerCode(), providerRuntimeConfig.priority() + 1);
        }

        /* 所有 Provider 全部失败时抛出统一错误。 */
        throw lastException == null
                ? new BusinessException("LLM_PROVIDER_UNAVAILABLE", "当前没有可用的 LLM Provider", HttpStatus.SERVICE_UNAVAILABLE)
                : lastException;
    }

    /*
     * 递归执行流式追问路由。
     *
     * @param providerRuntimeConfigs Provider 配置列表
     * @param index 当前下标
     * @param invocationId 调用链路 ID
     * @param context 追问上下文
     * @param lastException 上一次失败异常
     * @return 文本流
     */
    private Flux<String> streamFollowUp(
            List<ProviderRuntimeConfig> providerRuntimeConfigs,
            int index,
            String invocationId,
            FollowUpGenerationContext context,
            BusinessException lastException
    ) {
        /* 如果已经没有更多 Provider，则抛出最终错误。 */
        if (index >= providerRuntimeConfigs.size()) {
            return Flux.error(lastException == null
                    ? new BusinessException("LLM_PROVIDER_UNAVAILABLE", "当前没有可用的 LLM Provider", HttpStatus.SERVICE_UNAVAILABLE)
                    : lastException);
        }

        /* 读取当前 Provider 配置和实现。 */
        ProviderRuntimeConfig providerRuntimeConfig = providerRuntimeConfigs.get(index);
        ProviderChatGateway providerChatGateway = findGateway(providerRuntimeConfig.providerCode());
        ProviderHealthResult healthResult = providerChatGateway.checkHealth(providerRuntimeConfig);

        /* 非健康 Provider 直接尝试下一个。 */
        if (!healthResult.healthy()) {
            log.warn("ai.stream.skip invocationId={} provider={} reason={}",
                    invocationId, providerRuntimeConfig.providerCode(), healthResult.message());
            BusinessException nextException = lastException;
            if (nextException == null && healthResult.businessException() != null) {
                nextException = healthResult.businessException();
            }
            return streamFollowUp(providerRuntimeConfigs, index + 1, invocationId, context, nextException);
        }

        /* 构造当前 Provider 的流式执行；仅在尚未产生 chunk 时允许降级。 */
        AtomicBoolean emitted = new AtomicBoolean(false);
        log.info("ai.stream.start invocationId={} provider={} model={}",
                invocationId, providerRuntimeConfig.providerCode(), providerRuntimeConfig.modelName());
        return providerChatGateway.streamFollowUp(providerRuntimeConfig, context)
                .doOnNext(chunk -> emitted.set(true))
                .doOnComplete(() -> log.info("ai.stream.success invocationId={} provider={}",
                        invocationId, providerRuntimeConfig.providerCode()))
                .onErrorResume(exception -> {
                    BusinessException currentException = exception instanceof BusinessException businessException
                            ? businessException
                            : toUnavailableException(providerRuntimeConfig.providerCode(), exception);

                    log.warn("ai.stream.failure invocationId={} provider={} emitted={} message={}",
                            invocationId,
                            providerRuntimeConfig.providerCode(),
                            emitted.get(),
                            currentException.getMessage());

                    /* 已经开始输出时，不再尝试无缝切换，避免破坏前端流式体验。 */
                    if (emitted.get()) {
                        return Flux.error(currentException);
                    }

                    /* 未输出任何 chunk 时才降级到下一个 Provider。 */
                    log.warn("ai.stream.fallback invocationId={} provider={} nextPriority={}",
                            invocationId, providerRuntimeConfig.providerCode(), providerRuntimeConfig.priority() + 1);
                    return streamFollowUp(
                            providerRuntimeConfigs,
                            index + 1,
                            invocationId,
                            context,
                            lastException == null ? currentException : lastException
                    );
                });
    }

    /*
     * 查找指定 Provider 对应的网关实现。
     *
     * @param providerCode Provider 编码
     * @return Provider 网关
     */
    private ProviderChatGateway findGateway(String providerCode) {
        /* 通过 supports 选择对应实现，避免在路由层硬编码厂商细节。 */
        return providerChatGateways.stream()
                .filter(item -> item.supports(providerCode))
                .findFirst()
                .orElseThrow(() -> new BusinessException(
                        "LLM_PROVIDER_UNAVAILABLE",
                        "未找到 Provider 实现: " + providerCode,
                        HttpStatus.SERVICE_UNAVAILABLE
                ));
    }

    /*
     * 标准化最大尝试次数。
     *
     * @param providerRuntimeConfig Provider 配置
     * @return 尝试次数
     */
    private int normalizeMaxAttempts(ProviderRuntimeConfig providerRuntimeConfig) {
        /* 数据库未配置时回退到全局默认值。 */
        return Math.max(1, providerRuntimeConfig.maxAttempts() > 0
                ? providerRuntimeConfig.maxAttempts()
                : providerRoutingProperties.getDefaultMaxAttempts());
    }

    /*
     * 生成调用链路 ID。
     *
     * @param prefix 业务前缀
     * @return 调用链路 ID
     */
    private String newInvocationId(String prefix) {
        /* 使用短 UUID 便于日志检索。 */
        return prefix + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    /*
     * 构造统一的 Provider 不可用异常。
     *
     * @param providerCode Provider 编码
     * @param exception 原始异常
     * @return 业务异常
     */
    private BusinessException toUnavailableException(String providerCode, Throwable exception) {
        /* 将底层异常统一收口为业务错误。 */
        return new BusinessException(
                "LLM_PROVIDER_UNAVAILABLE",
                providerCode + " 调用失败: " + exception.getMessage(),
                HttpStatus.SERVICE_UNAVAILABLE
        );
    }
}
