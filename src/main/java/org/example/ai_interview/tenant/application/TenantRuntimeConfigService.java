package org.example.ai_interview.tenant.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.common.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/*
 * 租户运行时配置解析服务。
 *
 * CTO 视角：
 * 此服务收敛所有租户级策略的运行时解析，不散落在 Controller 或业务服务中。
 * 支持的策略：
 * - AI_PROVIDER_POLICY：Provider 优先级和禁用列表
 * - PROMPT_POLICY：Prompt 模板选择策略
 * - KNOWLEDGE_POLICY：知识检索策略
 * - VOICE_POLICY：语音配置
 * - BRAND_THEME：品牌主题
 */
@Service
public class TenantRuntimeConfigService {

    /* 租户配置应用服务，负责配置的 CRUD 和查询 */
    private final TenantConfigApplicationService tenantConfigApplicationService;

    /* JSON 对象映射器，用于解析策略 JSON */
    private final ObjectMapper objectMapper;

    /*
     * 构造函数，依赖注入所需服务。
     *
     * @param tenantConfigApplicationService 租户配置应用服务
     * @param objectMapper JSON 对象映射器
     */
    public TenantRuntimeConfigService(
            TenantConfigApplicationService tenantConfigApplicationService,
            ObjectMapper objectMapper
    ) {
        /* 保存租户配置服务依赖 */
        this.tenantConfigApplicationService = tenantConfigApplicationService;

        /* 保存 JSON 映射器依赖 */
        this.objectMapper = objectMapper;
    }

    /*
     * 获取当前租户 ID。
     *
     * @return 租户 ID，未登录时返回 null
     */
    private Long getCurrentTenantId() {
        /* 从安全上下文获取当前租户 ID */
        return SecurityUtils.currentTenantId();
    }

    /*
     * 获取租户配置值 JSON。
     *
     * @param configCode 配置编码
     * @return 配置值 JSON 字符串
     */
    private String getConfigValue(String configCode) {
        /* 获取当前租户 ID */
        Long tenantId = getCurrentTenantId();

        /* 未登录时返回 null */
        if (tenantId == null) {
            return null;
        }

        /* 从配置服务获取配置值 */
        return tenantConfigApplicationService.getConfigValue(tenantId, configCode, null);
    }

    /*
     * 获取 AI Provider 策略。
     *
     * JSON 结构示例：
     * {
     *   "enabledProviders": ["openai", "deepseek"],
     *   "disabledProviders": ["gemini"],
     *   "priorityOverrides": {"deepseek": 10},
     *   "modelOverrides": {"openai": "gpt-4-turbo"}
     * }
     *
     * @return 策略 Map，未配置时返回空 Map
     */
    public Map<String, Object> getAiProviderPolicy() {
        /* 获取 AI_PROVIDER_POLICY 配置值 */
        String json = getConfigValue("AI_PROVIDER_POLICY");

        /* 解析 JSON 并返回策略 Map */
        return parseJson(json);
    }

    /*
     * 加载租户级 AI Provider 策略（强类型）。
     *
     * @return 策略对象，未配置时返回 null
     */
    public TenantAiProviderPolicy loadAiProviderPolicy() {
        Map<String, Object> policy = getAiProviderPolicy();
        if (policy.isEmpty()) {
            return null;
        }

        String primary = null;
        if (policy.get("primaryProviderCode") instanceof String s) {
            primary = s;
        }

        List<String> fallbacks = List.of();
        if (policy.get("fallbackProviderCodes") instanceof List<?> list) {
            fallbacks = list.stream().map(String::valueOf).toList();
        }

        return new TenantAiProviderPolicy(primary, fallbacks);
    }

    /*
     * 获取 Prompt 策略。
     *
     * JSON 结构示例：
     * {
     *   "defaultFollowUpTemplate": "FOLLOW_UP_V2",
     *   "defaultReportTemplate": "REPORT_V2",
     *   "templateOverrides": {
     *     "java-backend": "FOLLOW_UP_JAVA",
     *     "frontend": "FOLLOW_UP_FRONTEND"
     *   }
     * }
     *
     * @return 策略 Map，未配置时返回空 Map
     */
    public Map<String, Object> getPromptPolicy() {
        /* 获取 PROMPT_POLICY 配置值 */
        String json = getConfigValue("PROMPT_POLICY");

        /* 解析 JSON 并返回策略 Map */
        return parseJson(json);
    }

    /*
     * 获取知识检索策略。
     *
     * JSON 结构示例：
     * {
     *   "enabled": true,
     *   "topK": 5,
     *   "similarityThreshold": 0.7,
     *   "allowedDocumentTypes": ["jd", "knowledge"],
     *   "boostByTemplate": true
     * }
     *
     * @return 策略 Map，未配置时返回空 Map
     */
    public Map<String, Object> getKnowledgePolicy() {
        /* 获取 KNOWLEDGE_POLICY 配置值 */
        String json = getConfigValue("KNOWLEDGE_POLICY");

        /* 解析 JSON 并返回策略 Map */
        return parseJson(json);
    }

    /*
     * 获取语音策略。
     *
     * JSON 结构示例：
     * {
     *   "ttsEnabled": true,
     *   "asrEnabled": true,
     *   "defaultVoiceId": "alloy",
     *   "speed": 1.0
     * }
     *
     * @return 策略 Map，未配置时返回空 Map
     */
    public Map<String, Object> getVoicePolicy() {
        /* 获取 VOICE_POLICY 配置值 */
        String json = getConfigValue("VOICE_POLICY");

        /* 解析 JSON 并返回策略 Map */
        return parseJson(json);
    }

    /*
     * 获取品牌主题策略。
     *
     * JSON 结构示例：
     * {
     *   "primaryColor": "#1890ff",
     *   "logoUrl": "https://example.com/logo.png",
     *   "tenantName": "某某科技"
     * }
     *
     * @return 策略 Map，未配置时返回空 Map
     */
    public Map<String, Object> getBrandTheme() {
        /* 获取 BRAND_THEME 配置值 */
        String json = getConfigValue("BRAND_THEME");

        /* 解析 JSON 并返回策略 Map */
        return parseJson(json);
    }

    /*
     * 判断租户级 RAG 是否启用。
     *
     * @param globalRagEnabled 全局 RAG 开关
     * @return 租户级 RAG 是否启用
     */
    public boolean isTenantRagEnabled(boolean globalRagEnabled) {
        /* 全局未启用时直接返回 false */
        if (!globalRagEnabled) {
            return false;
        }

        /* 获取知识策略 */
        Map<String, Object> knowledgePolicy = getKnowledgePolicy();

        /* 策略为空时返回全局开关值 */
        if (knowledgePolicy.isEmpty()) {
            return globalRagEnabled;
        }

        /* 检查租户级 enabled 配置 */
        Object enabledObj = knowledgePolicy.get("enabled");
        if (enabledObj instanceof Boolean enabled) {
            return enabled;
        }

        /* 默认返回全局开关值 */
        return globalRagEnabled;
    }

    /*
     * 解析 JSON 字符串为 Map。
     *
     * @param json JSON 字符串
     * @return Map，解析失败或为空时返回空 Map
     */
    private Map<String, Object> parseJson(String json) {
        /* 空字符串时返回空 Map */
        if (!StringUtils.hasText(json)) {
            return Map.of();
        }

        try {
            /* 解析 JSON 为 Map */
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            /* 解析失败时返回空 Map，避免影响主流程 */
            return Map.of();
        }
    }
}
