package org.example.ai_interview.tenant.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.tenant.domain.TenantConfigEntity;
import org.example.ai_interview.tenant.infrastructure.mapper.TenantConfigMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/*
 * 租户配置应用服务。
 *
 * CTO 视角：
 * 租户配置是 SaaS 平台化的核心，支撑租户级 AI 策略、Prompt 策略、知识策略等运行时配置。
 * 所有配置解析收敛到此服务，不散落在 Controller 或其他业务服务中。
 */
@Service
public class TenantConfigApplicationService {

    /* 租户配置 Mapper，负责数据库访问 */
    private final TenantConfigMapper tenantConfigMapper;

    /*
     * 构造函数，依赖注入 TenantConfigMapper。
     *
     * @param tenantConfigMapper 租户配置 Mapper
     */
    public TenantConfigApplicationService(TenantConfigMapper tenantConfigMapper) {
        /* 保存 Mapper 依赖，用于后续数据库操作 */
        this.tenantConfigMapper = tenantConfigMapper;
    }

    /*
     * 分页查询租户配置。
     *
     * @param tenantId 租户 ID，用于按租户隔离配置
     * @param page 页码，从 1 开始
     * @param pageSize 每页大小
     * @return 分页结果，包含配置列表和分页信息
     */
    public PageResponse<TenantConfigEntity> listConfigs(Long tenantId, int page, int pageSize) {
        /* 创建分页参数对象 */
        Page<TenantConfigEntity> pageParam = new Page<>(page, pageSize);

        /* 构建查询条件：按租户 ID 过滤，按更新时间倒序排序 */
        LambdaQueryWrapper<TenantConfigEntity> wrapper = new LambdaQueryWrapper<TenantConfigEntity>()
                .eq(TenantConfigEntity::getTenantId, tenantId)
                .orderByDesc(TenantConfigEntity::getUpdatedAt);

        /* 执行分页查询 */
        Page<TenantConfigEntity> result = tenantConfigMapper.selectPage(pageParam, wrapper);

        /* 组装分页响应对象 */
        PageResponse<TenantConfigEntity> response = new PageResponse<>();
        response.setPage(result.getCurrent());
        response.setPageSize(result.getSize());
        response.setTotal(result.getTotal());
        response.setItems(result.getRecords());

        /* 返回分页结果 */
        return response;
    }

    /*
     * 查询单个租户配置。
     *
     * @param id 配置 ID
     * @return 配置实体
     * @throws BusinessException 配置不存在时抛出异常
     */
    public TenantConfigEntity getConfig(Long id) {
        /* 根据 ID 查询配置 */
        TenantConfigEntity config = tenantConfigMapper.selectById(id);

        /* 配置不存在时抛出业务异常 */
        if (config == null) {
            throw new BusinessException("TENANT_CONFIG_NOT_FOUND", "租户配置不存在", HttpStatus.NOT_FOUND);
        }

        /* 返回配置实体 */
        return config;
    }

    /*
     * 通过租户 ID 和配置编码查询配置。
     *
     * @param tenantId 租户 ID
     * @param configCode 配置编码
     * @return 配置实体，不存在时返回 null
     */
    public TenantConfigEntity getConfigByCode(Long tenantId, String configCode) {
        /* 构建查询条件：按租户 ID 和配置编码精确匹配 */
        LambdaQueryWrapper<TenantConfigEntity> wrapper = new LambdaQueryWrapper<TenantConfigEntity>()
                .eq(TenantConfigEntity::getTenantId, tenantId)
                .eq(TenantConfigEntity::getConfigCode, configCode);

        /* 执行查询并返回结果 */
        return tenantConfigMapper.selectOne(wrapper);
    }

    /*
     * 获取配置值 JSON，不存在时返回默认值。
     *
     * @param tenantId 租户 ID
     * @param configCode 配置编码
     * @param defaultValue 默认值，当配置不存在或未启用时返回
     * @return 配置值 JSON 字符串
     */
    public String getConfigValue(Long tenantId, String configCode, String defaultValue) {
        /* 查询配置 */
        TenantConfigEntity config = getConfigByCode(tenantId, configCode);

        /* 配置不存在或未启用时返回默认值 */
        if (config == null || !"ACTIVE".equals(config.getStatus())) {
            return defaultValue;
        }

        /* 返回配置值 JSON，如果为空则返回默认值 */
        return StringUtils.hasText(config.getConfigValueJson()) ? config.getConfigValueJson() : defaultValue;
    }

    /*
     * 创建或更新租户配置（Upsert 操作）。
     *
     * @param tenantId 租户 ID
     * @param configCode 配置编码
     * @param configName 配置名称
     * @param configValueJson 配置值 JSON
     * @return 创建或更新后的配置实体
     */
    public TenantConfigEntity upsertConfig(Long tenantId, String configCode, String configName, String configValueJson) {
        /* 查询是否已存在相同编码的配置 */
        TenantConfigEntity existing = getConfigByCode(tenantId, configCode);

        /* 不存在时创建新配置 */
        if (existing == null) {
            /* 创建新的配置实体 */
            TenantConfigEntity newConfig = new TenantConfigEntity();
            newConfig.setTenantId(tenantId);
            newConfig.setConfigCode(configCode);
            newConfig.setConfigName(configName);
            newConfig.setConfigValueJson(configValueJson);
            newConfig.setStatus("ACTIVE");
            newConfig.setCreatedAt(LocalDateTime.now());
            newConfig.setUpdatedAt(LocalDateTime.now());

            /* 插入数据库 */
            tenantConfigMapper.insert(newConfig);

            /* 返回新创建的配置 */
            return newConfig;
        }

        /* 已存在时更新配置 */
        if (StringUtils.hasText(configName)) {
            existing.setConfigName(configName);
        }
        if (configValueJson != null) {
            existing.setConfigValueJson(configValueJson);
        }
        existing.setUpdatedAt(LocalDateTime.now());

        /* 更新数据库 */
        tenantConfigMapper.updateById(existing);

        /* 返回更新后的配置 */
        return existing;
    }

    /*
     * 删除租户配置（软删除，将状态设置为 DISABLED）。
     *
     * @param id 配置 ID
     */
    public void deleteConfig(Long id) {
        /* 查询配置是否存在 */
        TenantConfigEntity config = getConfig(id);

        /* 软删除：将状态设置为 DISABLED */
        config.setStatus("DISABLED");
        config.setUpdatedAt(LocalDateTime.now());

        /* 更新数据库 */
        tenantConfigMapper.updateById(config);
    }

    /*
     * 查询租户所有启用的配置。
     *
     * @param tenantId 租户 ID
     * @return 配置列表
     */
    public List<TenantConfigEntity> listAllConfigs(Long tenantId) {
        /* 构建查询条件：按租户 ID 过滤，只查询启用状态的配置 */
        LambdaQueryWrapper<TenantConfigEntity> wrapper = new LambdaQueryWrapper<TenantConfigEntity>()
                .eq(TenantConfigEntity::getTenantId, tenantId)
                .eq(TenantConfigEntity::getStatus, "ACTIVE");

        /* 执行查询并返回结果 */
        return tenantConfigMapper.selectList(wrapper);
    }
}
