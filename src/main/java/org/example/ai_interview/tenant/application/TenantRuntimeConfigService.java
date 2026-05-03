package org.example.ai_interview.tenant.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.tenant.domain.TenantConfigEntity;
import org.example.ai_interview.tenant.infrastructure.mapper.TenantConfigMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * 租户运行时配置服务。
 *
 * CTO 视角：
 * tenant_configs 只有先被解析成运行时对象，后续 AI 平台和 RAG 才能真正按租户策略生效。
 */
@Service
public class TenantRuntimeConfigService {

    /*
     * 租户配置 Mapper。
     *
     * 说明：
     * 负责读取 tenant_configs 中的结构化租户配置。
     */
    private final TenantConfigMapper tenantConfigMapper;

    /*
     * JSON 解析器。
     *
     * 说明：
     * 用于把 config_value_json 解析成稳定对象模型。
     */
    private final ObjectMapper objectMapper;

    /*
     * 构造租户运行时配置服务。
     *
     * @param tenantConfigMapper 租户配置 Mapper
     * @param objectMapper JSON 解析器
     */
    public TenantRuntimeConfigService(
            TenantConfigMapper tenantConfigMapper,
            ObjectMapper objectMapper
    ) {
        /* 保存租户配置 Mapper。 */
        this.tenantConfigMapper = tenantConfigMapper;

        /* 保存 JSON 解析器。 */
        this.objectMapper = objectMapper;
    }

    /*
     * 读取当前租户 AI Provider 策略。
     *
     * @return 租户 Provider 策略；若未配置则返回 null
     */
    public TenantAiProviderPolicy loadAiProviderPolicy() {
        /* 当前请求无租户上下文时，直接返回空策略。 */
        Long tenantId = SecurityUtils.currentTenantId();
        if (tenantId == null) {
            return null;
        }

        /* 查询当前租户的 AI provider 策略配置。 */
        TenantConfigEntity entity = findActiveConfig(tenantId, "AI_PROVIDER_POLICY");
        if (entity == null || !StringUtils.hasText(entity.getConfigValueJson())) {
            return null;
        }

        try {
            /* 解析 JSON 策略结构。 */
            Map<String, Object> value = objectMapper.readValue(entity.getConfigValueJson(), new TypeReference<LinkedHashMap<String, Object>>() {
            });
            String primaryProvider = value.get("primaryProvider") == null ? null : String.valueOf(value.get("primaryProvider")).trim().toLowerCase();
            List<String> fallbackProviders = value.get("fallbackProviders") instanceof List<?> list
                    ? list.stream().map(String::valueOf).map(item -> item.trim().toLowerCase()).filter(item -> !item.isBlank()).toList()
                    : List.of();
            if (!StringUtils.hasText(primaryProvider) && fallbackProviders.isEmpty()) {
                return null;
            }
            return new TenantAiProviderPolicy(primaryProvider, fallbackProviders);
        } catch (Exception exception) {
            /* 配置异常时回退到系统默认策略，避免租户错误配置拖垮主链路。 */
            return null;
        }
    }

    /*
     * 判断当前租户 RAG 是否启用。
     *
     * @param globalEnabled 全局 RAG 开关
     * @return 最终是否启用
     */
    public boolean isTenantRagEnabled(boolean globalEnabled) {
        /* 全局关闭时，无论租户怎么配都不能开启。 */
        if (!globalEnabled) {
            return false;
        }

        /* 没有租户上下文时沿用全局开关。 */
        Long tenantId = SecurityUtils.currentTenantId();
        if (tenantId == null) {
            return true;
        }

        /* 查询当前租户 RAG 开关配置。 */
        TenantConfigEntity entity = findActiveConfig(tenantId, "RAG_SWITCH");
        if (entity == null || !StringUtils.hasText(entity.getConfigValueJson())) {
            return true;
        }

        try {
            /* 解析 enabled 布尔值。 */
            Map<String, Object> value = objectMapper.readValue(entity.getConfigValueJson(), new TypeReference<LinkedHashMap<String, Object>>() {
            });
            Object enabled = value.get("enabled");
            return enabled == null || Boolean.parseBoolean(String.valueOf(enabled));
        } catch (Exception exception) {
            /* 解析失败时回退全局开关，避免错误配置把知识增强直接打挂。 */
            return true;
        }
    }

    /*
     * 查询指定租户的有效配置。
     *
     * @param tenantId 租户 ID
     * @param configCode 配置编码
     * @return 配置实体
     */
    private TenantConfigEntity findActiveConfig(Long tenantId, String configCode) {
        /* 只读取 ACTIVE 状态配置。 */
        return tenantConfigMapper.selectOne(new LambdaQueryWrapper<TenantConfigEntity>()
                .eq(TenantConfigEntity::getTenantId, tenantId)
                .eq(TenantConfigEntity::getConfigCode, configCode)
                .eq(TenantConfigEntity::getStatus, "ACTIVE"));
    }
}
