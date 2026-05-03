package org.example.ai_interview.ai.application;

import java.util.List;

/*
 * Provider 配置解析器。
 *
 * CTO 视角：
 * 路由层不应该直接理解数据库表结构和环境变量命名规则，
 * 运行时配置统一由解析器负责拼装。
 */
public interface ProviderConfigResolver {

    /*
     * 解析所有已启用的 Provider 运行时配置。
     *
     * @return 已按优先级排序的 Provider 配置列表
     */
    List<ProviderRuntimeConfig> resolveEnabledProviders();
}
