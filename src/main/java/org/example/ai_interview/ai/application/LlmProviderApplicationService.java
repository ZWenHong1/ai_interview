package org.example.ai_interview.ai.application;

import org.example.ai_interview.ai.infrastructure.LlmProviderRepository;
import org.example.ai_interview.tenant.application.TenantRuntimeConfigService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/*
 * LLM Provider 应用服务。
 *
 * CTO 视角：
 * 多 Provider 路由是 AI 能力域的基础，不应该散落在面试控制器中。
 * 支持租户级 AI_PROVIDER_POLICY 策略过滤 Provider。
 */
@Service
public class LlmProviderApplicationService {

    /*
     * Provider 仓储。
     *
     * 说明：
     * 当前从 MySQL 读取 Provider 配置目录。
     */
    private final LlmProviderRepository llmProviderRepository;

    /* 租户运行时配置服务，用于获取 AI_PROVIDER_POLICY */
    private final TenantRuntimeConfigService tenantRuntimeConfigService;

    /*
     * 构造 Provider 应用服务。
     *
     * @param llmProviderRepository Provider 仓储
     * @param tenantRuntimeConfigService 租户运行时配置服务
     */
    public LlmProviderApplicationService(
            LlmProviderRepository llmProviderRepository,
            TenantRuntimeConfigService tenantRuntimeConfigService
    ) {
        /* 保存仓储依赖。 */
        this.llmProviderRepository = llmProviderRepository;

        /* 保存租户配置服务依赖。 */
        this.tenantRuntimeConfigService = tenantRuntimeConfigService;
    }

    /*
     * 查询 LLM Provider 列表（支持租户级策略过滤）。
     *
     * @return Provider 列表
     */
    public List<Map<String, Object>> listProviders() {
        /* 从 MySQL 读取启用的 Provider 列表。 */
        List<Map<String, Object>> providers = llmProviderRepository.findEnabledProviders();

        /* 应用租户级 AI_PROVIDER_POLICY 策略过滤 */
        return applyProviderPolicy(providers);
    }

    /*
     * 查询指定 Provider 配置。
     *
     * @param providerCode Provider 编码
     * @return Provider 配置
     */
    public Map<String, Object> getProvider(String providerCode) {
        /* 返回单个 Provider 配置，用于真实模型调用时解析默认模型。 */
        return llmProviderRepository.findProviderByCode(providerCode);
    }

    /*
     * 应用租户级 AI_PROVIDER_POLICY 策略过滤。
     *
     * @param providers 原始 Provider 列表
     * @return 过滤后的 Provider 列表
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> applyProviderPolicy(List<Map<String, Object>> providers) {
        /* 获取租户级 Provider 策略 */
        Map<String, Object> providerPolicy = tenantRuntimeConfigService.getAiProviderPolicy();

        /* 策略为空时返回原始列表 */
        if (providerPolicy.isEmpty()) {
            return providers;
        }

        /* 获取禁用的 Provider 列表 */
        Object disabledObj = providerPolicy.get("disabledProviders");
        if (disabledObj instanceof List<?> disabledList) {
            /* 过滤掉被禁用的 Provider */
            return providers.stream()
                    .filter(provider -> {
                        String code = String.valueOf(provider.getOrDefault("providerCode", ""));
                        return !disabledList.contains(code);
                    })
                    .toList();
        }

        /* 没有禁用列表时返回原始列表 */
        return providers;
    }
}
