package org.example.ai_interview.ai.application;

import org.example.ai_interview.ai.infrastructure.LlmProviderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/*
 * LLM Provider 应用服务。
 *
 * CTO 视角：
 * 多 Provider 路由是 AI 能力域的基础，不应该散落在面试控制器中。
 * 后续这里会演进出 Provider 健康检查、优先级路由、成本统计和降级策略。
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

    /*
     * 构造 Provider 应用服务。
     *
     * @param llmProviderRepository Provider 仓储
     */
    public LlmProviderApplicationService(LlmProviderRepository llmProviderRepository) {
        /* 保存仓储依赖。 */
        this.llmProviderRepository = llmProviderRepository;
    }

    /*
     * 查询 LLM Provider 列表。
     *
     * @return Provider 列表
     */
    public List<Map<String, Object>> listProviders() {
        /* 直接从 MySQL 读取启用的 Provider 列表。 */
        return llmProviderRepository.findEnabledProviders();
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
}
