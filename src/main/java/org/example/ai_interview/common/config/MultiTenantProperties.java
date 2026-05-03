package org.example.ai_interview.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/*
 * 多租户配置属性。
 *
 * CTO 视角：
 * 多租户配置支持 SaaS 化部署，不同租户的数据完全隔离。
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.multi-tenant")
public class MultiTenantProperties {

    private boolean enabled = false;
    private String tenantColumn = "organization_id";
    private List<String> ignoreTables = List.of();
}
