package org.example.ai_interview.ai.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.ai.domain.LlmProviderConfigEntity;
import org.example.ai_interview.ai.infrastructure.DeepSeekProperties;
import org.example.ai_interview.ai.infrastructure.GeminiProperties;
import org.example.ai_interview.ai.infrastructure.OpenAiProperties;
import org.example.ai_interview.ai.infrastructure.OpenAiResponseProperties;
import org.example.ai_interview.ai.infrastructure.mapper.LlmProviderConfigMapper;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.tenant.application.TenantAiProviderPolicy;
import org.example.ai_interview.tenant.application.TenantRuntimeConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/*
 * LLM Provider 配置解析器。
 *
 * CTO 视角：
 * 运行时配置要同时吸收数据库配置和环境默认值，
 * 并向上层提供统一、稳定的对象模型。
 */
@Component
public class LlmProviderConfigResolver implements ProviderConfigResolver {

    /*
     * Provider 配置 Mapper。
     *
     * 说明：
     * 负责读取 MySQL 中的 Provider 目录配置。
     */
    private final LlmProviderConfigMapper llmProviderConfigMapper;

    /*
     * Provider 配置供应器。
     *
     * 说明：
     * 默认从 MyBatis Mapper 读取；测试中可以替换成内存数据源。
     */
    private final Supplier<List<LlmProviderConfigEntity>> providerEntitySupplier;

    /*
     * OpenAI 默认配置。
     */
    private final OpenAiProperties openAiProperties;

    /*
     * DeepSeek 默认配置。
     */
    private final DeepSeekProperties deepSeekProperties;

    /*
     * OpenAI Responses 默认配置。
     */
    private final OpenAiResponseProperties openAiResponseProperties;

    /*
     * Gemini 默认配置。
     */
    private final GeminiProperties geminiProperties;

    /*
     * JSON 解析器。
     */
    private final ObjectMapper objectMapper;

    /*
     * 租户运行时配置服务。
     *
     * 说明：
     * 用于在解析 Provider 列表时叠加租户级路由策略。
     */
    private final TenantRuntimeConfigService tenantRuntimeConfigService;

    /*
     * 构造配置解析器。
     *
     * @param llmProviderConfigMapper Provider 配置 Mapper
     * @param openAiProperties OpenAI 默认配置
     * @param deepSeekProperties DeepSeek 默认配置
     * @param geminiProperties Gemini 默认配置
     * @param objectMapper JSON 解析器
     */
    @Autowired
    public LlmProviderConfigResolver(
            LlmProviderConfigMapper llmProviderConfigMapper,
            OpenAiProperties openAiProperties,
            OpenAiResponseProperties openAiResponseProperties,
            DeepSeekProperties deepSeekProperties,
            GeminiProperties geminiProperties,
            TenantRuntimeConfigService tenantRuntimeConfigService,
            ObjectMapper objectMapper
    ) {
        /* 保存 Mapper 依赖。 */
        this.llmProviderConfigMapper = llmProviderConfigMapper;

        /* 生产环境默认使用数据库数据源。 */
        this.providerEntitySupplier = () -> llmProviderConfigMapper.selectList(null);

        /* 保存 OpenAI 配置依赖。 */
        this.openAiProperties = openAiProperties;

        /* 保存 OpenAI Responses 配置依赖。 */
        this.openAiResponseProperties = openAiResponseProperties;

        /* 保存 DeepSeek 配置依赖。 */
        this.deepSeekProperties = deepSeekProperties;

        /* 保存 Gemini 配置依赖。 */
        this.geminiProperties = geminiProperties;

        /* 保存租户运行时配置服务。 */
        this.tenantRuntimeConfigService = tenantRuntimeConfigService;

        /* 保存 JSON 解析依赖。 */
        this.objectMapper = objectMapper;
    }

    /*
     * 测试用构造器。
     *
     * @param providerEntitySupplier Provider 配置供应器
     * @param openAiProperties OpenAI 默认配置
     * @param deepSeekProperties DeepSeek 默认配置
     * @param geminiProperties Gemini 默认配置
     * @param objectMapper JSON 解析器
     */
    LlmProviderConfigResolver(
            Supplier<List<LlmProviderConfigEntity>> providerEntitySupplier,
            OpenAiProperties openAiProperties,
            OpenAiResponseProperties openAiResponseProperties,
            DeepSeekProperties deepSeekProperties,
            GeminiProperties geminiProperties,
            TenantRuntimeConfigService tenantRuntimeConfigService,
            ObjectMapper objectMapper
    ) {
        /* 测试场景不依赖数据库 Mapper。 */
        this.llmProviderConfigMapper = null;

        /* 使用注入的内存供应器。 */
        this.providerEntitySupplier = providerEntitySupplier;

        /* 保存 OpenAI 配置依赖。 */
        this.openAiProperties = openAiProperties;

        /* 保存 OpenAI Responses 配置依赖。 */
        this.openAiResponseProperties = openAiResponseProperties;

        /* 保存 DeepSeek 配置依赖。 */
        this.deepSeekProperties = deepSeekProperties;

        /* 保存 Gemini 配置依赖。 */
        this.geminiProperties = geminiProperties;

        /* 保存租户运行时配置服务。 */
        this.tenantRuntimeConfigService = tenantRuntimeConfigService;

        /* 保存 JSON 解析依赖。 */
        this.objectMapper = objectMapper;
    }

    /*
     * 解析所有启用中的 Provider 配置。
     *
     * @return Provider 运行时配置列表
     */
    @Override
    public List<ProviderRuntimeConfig> resolveEnabledProviders() {
        /* 读取全部 Provider 配置并过滤启用项。 */
        List<ProviderRuntimeConfig> providerRuntimeConfigs = providerEntitySupplier.get().stream()
                .filter(entity -> entity.getEnabled() != null && entity.getEnabled() == 1)
                .sorted(Comparator.comparingInt(entity -> entity.getPriority() == null ? Integer.MAX_VALUE : entity.getPriority()))
                .map(this::toRuntimeConfig)
                .toList();

        /* 如果租户配置了 provider 路由策略，则按租户顺序重排。 */
        return applyTenantProviderPolicy(providerRuntimeConfigs);
    }

    /*
     * 将数据库配置转换为运行时配置。
     *
     * @param entity Provider 配置实体
     * @return 运行时配置
     */
    private ProviderRuntimeConfig toRuntimeConfig(LlmProviderConfigEntity entity) {
        /* 先解析扩展配置 JSON。 */
        Map<String, Object> configMap = parseConfigMap(entity.getConfigJson());

        /* 读取 Provider 默认值集合。 */
        ProviderDefaults providerDefaults = resolveProviderDefaults(entity.getProviderCode());

        /* 合并最终配置。 */
        String baseUrl = StringUtils.hasText(entity.getBaseUrl()) ? entity.getBaseUrl() : providerDefaults.baseUrl();
        String modelName = StringUtils.hasText(entity.getDefaultModel()) ? entity.getDefaultModel() : providerDefaults.modelName();
        int maxAttempts = readInt(configMap, "maxAttempts", 2);
        int timeoutSeconds = readInt(configMap, "timeoutSeconds", providerDefaults.timeoutSeconds());
        boolean logRequests = readBoolean(configMap, "logRequests", false);

        /* 返回运行时配置对象。 */
        return new ProviderRuntimeConfig(
                entity.getProviderCode(),
                entity.getProviderName(),
                providerDefaults.apiKey(),
                baseUrl,
                modelName,
                true,
                entity.getPriority() == null ? Integer.MAX_VALUE : entity.getPriority(),
                maxAttempts,
                timeoutSeconds,
                logRequests,
                configMap
        );
    }

    /*
     * 解析扩展配置 JSON。
     *
     * @param configJson 配置 JSON
     * @return 配置 Map
     */
    private Map<String, Object> parseConfigMap(String configJson) {
        /* 空值直接返回空配置。 */
        if (!StringUtils.hasText(configJson)) {
            return Map.of();
        }

        try {
            /* 将配置 JSON 反序列化为稳定 Map。 */
            return objectMapper.readValue(configJson, new TypeReference<LinkedHashMap<String, Object>>() {
            });
        } catch (Exception exception) {
            /* 非法 JSON 直接中断启动流程，避免把坏配置带入生产调用。 */
            throw new BusinessException("PROVIDER_CONFIG_INVALID", "Provider 配置 JSON 非法: " + exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /*
     * 解析 Provider 默认值。
     *
     * @param providerCode Provider 编码
     * @return 默认值集合
     */
    private ProviderDefaults resolveProviderDefaults(String providerCode) {
        /* 按 Provider 编码返回环境默认值。 */
        return switch (providerCode == null ? "" : providerCode.toLowerCase()) {
            case "openai" -> new ProviderDefaults(
                    openAiProperties.getApiKey(),
                    openAiProperties.getBaseUrl(),
                    openAiProperties.getChatModel(),
                    (int) openAiProperties.getStreamTimeoutSeconds()
            );
            case "openai-response" -> new ProviderDefaults(
                    openAiResponseProperties.getApiKey(),
                    openAiResponseProperties.getBaseUrl(),
                    openAiResponseProperties.getChatModel(),
                    (int) openAiResponseProperties.getStreamTimeoutSeconds()
            );
            case "deepseek" -> new ProviderDefaults(
                    deepSeekProperties.getApiKey(),
                    deepSeekProperties.getBaseUrl(),
                    deepSeekProperties.getChatModel(),
                    (int) deepSeekProperties.getStreamTimeoutSeconds()
            );
            case "gemini" -> new ProviderDefaults(
                    geminiProperties.getApiKey(),
                    geminiProperties.getBaseUrl(),
                    geminiProperties.getChatModel(),
                    (int) geminiProperties.getStreamTimeoutSeconds()
            );
            default -> throw new BusinessException(
                    "LLM_PROVIDER_UNAVAILABLE",
                    "暂不支持的 Provider: " + providerCode,
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        };
    }

    /*
     * 应用租户级 Provider 路由策略。
     *
     * @param providerRuntimeConfigs 系统默认 Provider 列表
     * @return 应用租户策略后的 Provider 列表
     */
    private List<ProviderRuntimeConfig> applyTenantProviderPolicy(List<ProviderRuntimeConfig> providerRuntimeConfigs) {
        /* 未配置租户策略时直接返回默认列表。 */
        TenantAiProviderPolicy policy = tenantRuntimeConfigService.loadAiProviderPolicy();
        if (policy == null) {
            return providerRuntimeConfigs;
        }

        /* 构造租户期望顺序集合。 */
        Set<String> orderedProviderCodes = new LinkedHashSet<>();
        if (StringUtils.hasText(policy.primaryProviderCode())) {
            orderedProviderCodes.add(policy.primaryProviderCode().trim().toLowerCase());
        }
        for (String fallbackProviderCode : policy.fallbackProviderCodes()) {
            if (StringUtils.hasText(fallbackProviderCode)) {
                orderedProviderCodes.add(fallbackProviderCode.trim().toLowerCase());
            }
        }
        if (orderedProviderCodes.isEmpty()) {
            return providerRuntimeConfigs;
        }

        /* 先按租户顺序保留系统存在的 Provider。 */
        List<ProviderRuntimeConfig> reordered = orderedProviderCodes.stream()
                .map(code -> providerRuntimeConfigs.stream()
                        .filter(item -> item.providerCode().equalsIgnoreCase(code))
                        .findFirst()
                        .orElse(null))
                .filter(item -> item != null)
                .toList();

        /* 再把未在租户策略中声明的 Provider 追加到尾部，保留兜底能力。 */
        List<ProviderRuntimeConfig> tail = providerRuntimeConfigs.stream()
                .filter(item -> !orderedProviderCodes.contains(item.providerCode().toLowerCase()))
                .toList();
        return java.util.stream.Stream.concat(reordered.stream(), tail.stream()).toList();
    }

    /*
     * 读取整数配置。
     *
     * @param configMap 配置 Map
     * @param key 配置键
     * @param defaultValue 默认值
     * @return 整数值
     */
    private int readInt(Map<String, Object> configMap, String key, int defaultValue) {
        /* 未配置时回退默认值。 */
        Object value = configMap.get(key);
        if (value == null) {
            return defaultValue;
        }
        return Integer.parseInt(String.valueOf(value));
    }

    /*
     * 读取布尔配置。
     *
     * @param configMap 配置 Map
     * @param key 配置键
     * @param defaultValue 默认值
     * @return 布尔值
     */
    private boolean readBoolean(Map<String, Object> configMap, String key, boolean defaultValue) {
        /* 未配置时回退默认值。 */
        Object value = configMap.get(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(String.valueOf(value));
    }

    /*
     * Provider 默认值集合。
     */
    private record ProviderDefaults(
            String apiKey,
            String baseUrl,
            String modelName,
            int timeoutSeconds
    ) {
    }
}
