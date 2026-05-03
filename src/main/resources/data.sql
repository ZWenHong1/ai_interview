INSERT INTO users (external_id, display_name, role, status)
SELECT 'candidate-001', '演示候选人', 'CANDIDATE', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE external_id = 'candidate-001'
);

INSERT INTO organizations (org_code, org_name, status)
SELECT 'default-org', '默认企业', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM organizations WHERE org_code = 'default-org'
);

INSERT INTO tenants (tenant_code, tenant_name, package_name, contact_name, contact_phone, status, expires_at)
SELECT 'default-tenant', '默认租户', 'ENTERPRISE', '系统管理员', '000-0000-0000', 'ACTIVE', DATE_ADD(NOW(), INTERVAL 10 YEAR)
WHERE NOT EXISTS (
    SELECT 1 FROM tenants WHERE tenant_code = 'default-tenant'
);

UPDATE organizations
SET tenant_id = COALESCE(tenant_id, (SELECT id FROM tenants WHERE tenant_code = 'default-tenant' LIMIT 1))
WHERE org_code = 'default-org';

INSERT INTO sys_roles (role_code, role_name, description_text, status)
SELECT 'ADMIN', '系统管理员', '拥有后台管理、配置管理、组织管理和审计查看权限。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_roles WHERE role_code = 'ADMIN'
);

INSERT INTO sys_roles (role_code, role_name, description_text, status)
SELECT 'CANDIDATE', '候选人', '拥有候选人端面试、历史记录和个人偏好相关权限。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_roles WHERE role_code = 'CANDIDATE'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'admin:question:manage', '题库管理', 'QUESTION', '允许查看、新增、编辑、删除题库。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'admin:question:manage'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'admin:template:manage', '模板管理', 'TEMPLATE', '允许查看、新增、编辑、删除模板。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'admin:template:manage'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'admin:prompt:manage', 'Prompt 管理', 'PROMPT', '允许查看、新增、编辑、删除 Prompt 配置。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'admin:prompt:manage'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'admin:provider:manage', 'Provider 管理', 'LLM', '允许管理模型 Provider 配置。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'admin:provider:manage'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'admin:user:manage', '用户管理', 'USER', '允许管理后台用户、角色和权限。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'admin:user:manage'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'admin:organization:manage', '组织管理', 'ENTERPRISE', '允许管理企业组织数据。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'admin:organization:manage'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'admin:knowledge:manage', '知识库管理', 'KNOWLEDGE', '允许导入知识文档和执行知识检索。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'admin:knowledge:manage'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'admin:analytics:view', '查看分析看板', 'ANALYTICS', '允许查看后台分析指标。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'admin:analytics:view'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'admin:audit:view', '查看审计日志', 'AUDIT', '允许查看后台操作审计日志。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'admin:audit:view'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'admin:menu:manage', '菜单管理', 'MENU', '允许管理后台菜单、动态路由和菜单树结构。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'admin:menu:manage'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'admin:tenant:manage', '租户管理', 'TENANT', '允许管理租户主数据、租户配置和用户租户关系。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'admin:tenant:manage'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'candidate:interview:use', '候选人面试使用', 'INTERVIEW', '允许候选人创建、推进和结束面试。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'candidate:interview:use'
);

INSERT INTO sys_permissions (permission_code, permission_name, module_code, description_text, status)
SELECT 'candidate:history:view', '候选人历史查看', 'HISTORY', '允许候选人查看历史记录和面试报告。', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permissions WHERE permission_code = 'candidate:history:view'
);

INSERT INTO interview_templates (template_code, template_name, job_role, seniority_level, prompt_profile, status)
SELECT 'template-java-backend-mid', 'Java 后端中级面试', 'Java后端', 'mid', 'default', 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM interview_templates WHERE template_code = 'template-java-backend-mid'
);

UPDATE interview_templates
SET tenant_id = COALESCE(tenant_id, (SELECT id FROM tenants WHERE tenant_code = 'default-tenant' LIMIT 1))
WHERE template_code = 'template-java-backend-mid';

INSERT INTO sys_menus (
    parent_id, menu_code, menu_name, menu_type, route_path, route_name, component_path, redirect_path,
    icon, permission_code, sort_order, hidden, keep_alive, always_show, status
)
SELECT
    0, 'root-system', '系统管理', 'CATALOG', '/system', 'SystemRoot', 'Layout', '/system/user',
    'setting', NULL, 10, 0, 1, 1, 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menus WHERE menu_code = 'root-system'
);

INSERT INTO sys_menus (
    parent_id, menu_code, menu_name, menu_type, route_path, route_name, component_path, redirect_path,
    icon, permission_code, sort_order, hidden, keep_alive, always_show, status
)
SELECT
    (SELECT id FROM sys_menus WHERE menu_code = 'root-system'),
    'menu-user', '用户管理', 'MENU', 'user', 'SystemUser', 'views/system/user/index', NULL,
    'user', 'admin:user:manage', 11, 0, 1, 0, 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menus WHERE menu_code = 'menu-user'
);

INSERT INTO sys_menus (
    parent_id, menu_code, menu_name, menu_type, route_path, route_name, component_path, redirect_path,
    icon, permission_code, sort_order, hidden, keep_alive, always_show, status
)
SELECT
    (SELECT id FROM sys_menus WHERE menu_code = 'root-system'),
    'menu-role', '角色管理', 'MENU', 'role', 'SystemRole', 'views/system/role/index', NULL,
    'shield', 'admin:user:manage', 12, 0, 1, 0, 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menus WHERE menu_code = 'menu-role'
);

INSERT INTO sys_menus (
    parent_id, menu_code, menu_name, menu_type, route_path, route_name, component_path, redirect_path,
    icon, permission_code, sort_order, hidden, keep_alive, always_show, status
)
SELECT
    (SELECT id FROM sys_menus WHERE menu_code = 'root-system'),
    'menu-menu', '菜单管理', 'MENU', 'menu', 'SystemMenu', 'views/system/menu/index', NULL,
    'menu', 'admin:menu:manage', 13, 0, 1, 0, 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menus WHERE menu_code = 'menu-menu'
);

INSERT INTO sys_menus (
    parent_id, menu_code, menu_name, menu_type, route_path, route_name, component_path, redirect_path,
    icon, permission_code, sort_order, hidden, keep_alive, always_show, status
)
SELECT
    0, 'root-enterprise', '企业平台', 'CATALOG', '/enterprise', 'EnterpriseRoot', 'Layout', '/enterprise/organization',
    'office-building', NULL, 20, 0, 1, 1, 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menus WHERE menu_code = 'root-enterprise'
);

INSERT INTO sys_menus (
    parent_id, menu_code, menu_name, menu_type, route_path, route_name, component_path, redirect_path,
    icon, permission_code, sort_order, hidden, keep_alive, always_show, status
)
SELECT
    (SELECT id FROM sys_menus WHERE menu_code = 'root-enterprise'),
    'menu-organization', '组织管理', 'MENU', 'organization', 'EnterpriseOrganization', 'views/enterprise/organization/index', NULL,
    'apartment', 'admin:organization:manage', 21, 0, 1, 0, 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menus WHERE menu_code = 'menu-organization'
);

INSERT INTO sys_menus (
    parent_id, menu_code, menu_name, menu_type, route_path, route_name, component_path, redirect_path,
    icon, permission_code, sort_order, hidden, keep_alive, always_show, status
)
SELECT
    (SELECT id FROM sys_menus WHERE menu_code = 'root-enterprise'),
    'menu-tenant', '租户管理', 'MENU', 'tenant', 'EnterpriseTenant', 'views/enterprise/tenant/index', NULL,
    'company', 'admin:tenant:manage', 22, 0, 1, 0, 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menus WHERE menu_code = 'menu-tenant'
);

INSERT INTO llm_provider_configs (provider_code, provider_name, default_model, enabled, priority)
SELECT 'openai', 'OpenAI', 'gpt-4.1-mini', 1, 100
WHERE NOT EXISTS (
    SELECT 1 FROM llm_provider_configs WHERE provider_code = 'openai'
);

UPDATE llm_provider_configs
SET
    provider_name = 'OpenAI',
    base_url = COALESCE(base_url, 'https://api.openai.com/v1'),
    config_json = COALESCE(config_json, JSON_OBJECT('maxAttempts', 2, 'timeoutSeconds', 120, 'logRequests', false))
WHERE provider_code = 'openai';

INSERT INTO llm_provider_configs (provider_code, provider_name, base_url, default_model, enabled, priority, config_json)
SELECT
    'openai-response',
    'OpenAI-Response',
    'https://api.openai.com/v1',
    'gpt-4.1-mini',
    1,
    110,
    JSON_OBJECT('maxAttempts', 2, 'timeoutSeconds', 120, 'logRequests', false)
WHERE NOT EXISTS (
    SELECT 1 FROM llm_provider_configs WHERE provider_code = 'openai-response'
);

INSERT INTO llm_provider_configs (provider_code, provider_name, base_url, default_model, enabled, priority, config_json)
SELECT
    'gemini',
    'Gemini',
    'https://generativelanguage.googleapis.com/v1beta',
    'gemini-2.5-flash',
    1,
    120,
    JSON_OBJECT('maxAttempts', 2, 'timeoutSeconds', 120, 'logRequests', false)
WHERE NOT EXISTS (
    SELECT 1 FROM llm_provider_configs WHERE provider_code = 'gemini'
);

INSERT INTO tts_voice_catalog (voice_code, voice_name, provider_code, locale, gender, accent, enabled)
SELECT 'zh-CN-female-001', '中文女声 1', 'openai', 'zh-CN', 'FEMALE', 'mainland', 1
WHERE NOT EXISTS (
    SELECT 1 FROM tts_voice_catalog WHERE voice_code = 'zh-CN-female-001'
);

INSERT INTO question_banks (question_code, job_role, difficulty, question_type, content, reference_answer, status)
SELECT
    'java-mysql-001',
    'Java后端',
    'MEDIUM',
    'SCENARIO',
    '请说明一次你排查慢查询问题的完整过程。',
    '可以从慢查询日志、执行计划、索引、锁等待、缓存等角度展开。',
    'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM question_banks WHERE question_code = 'java-mysql-001'
);

UPDATE question_banks
SET tenant_id = COALESCE(tenant_id, (SELECT id FROM tenants WHERE tenant_code = 'default-tenant' LIMIT 1))
WHERE question_code = 'java-mysql-001';

INSERT INTO prompt_configs (prompt_code, prompt_name, prompt_type, content, status)
SELECT
    'followup-default',
    '默认追问 Prompt',
    'FOLLOW_UP',
    '你是一个专业的中文技术面试官，请基于最近消息生成下一条追问。',
    'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM prompt_configs WHERE prompt_code = 'followup-default'
);

UPDATE prompt_configs
SET tenant_id = COALESCE(tenant_id, (SELECT id FROM tenants WHERE tenant_code = 'default-tenant' LIMIT 1))
WHERE prompt_code = 'followup-default';

INSERT INTO prompt_configs (prompt_code, prompt_name, prompt_type, content, status)
SELECT
    'report-default',
    '默认报告 Prompt',
    'REPORT',
    '你是一个专业的中文技术面试评估官，请输出结构化 JSON 报告。',
    'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM prompt_configs WHERE prompt_code = 'report-default'
);

UPDATE prompt_configs
SET tenant_id = COALESCE(tenant_id, (SELECT id FROM tenants WHERE tenant_code = 'default-tenant' LIMIT 1))
WHERE prompt_code = 'report-default';

INSERT INTO interview_sessions (session_no, candidate_id, template_id, status, started_at, ended_at)
SELECT
    'session-20260421-000001',
    (SELECT id FROM users WHERE external_id = 'candidate-001'),
    (SELECT id FROM interview_templates WHERE template_code = 'template-java-backend-mid'),
    'ENDED',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM interview_sessions WHERE session_no = 'session-20260421-000001'
);

INSERT INTO interview_messages (message_no, session_id, sequence_no, speaker, content, provider_trace_id, latency_ms)
SELECT
    'msg-20260421-000001',
    (SELECT id FROM interview_sessions WHERE session_no = 'session-20260421-000001'),
    1,
    'CANDIDATE',
    '我通常会先通过慢查询日志定位 SQL。',
    NULL,
    NULL
WHERE NOT EXISTS (
    SELECT 1 FROM interview_messages WHERE message_no = 'msg-20260421-000001'
);

INSERT INTO interview_messages (message_no, session_id, sequence_no, speaker, content, provider_trace_id, latency_ms)
SELECT
    'msg-20260421-000002',
    (SELECT id FROM interview_sessions WHERE session_no = 'session-20260421-000001'),
    2,
    'AI_INTERVIEWER',
    '如果索引命中但仍然很慢，你下一步怎么排查？',
    'trace-seed-001',
    12
WHERE NOT EXISTS (
    SELECT 1 FROM interview_messages WHERE message_no = 'msg-20260421-000002'
);

UPDATE users
SET tenant_id = COALESCE(tenant_id, (SELECT id FROM tenants WHERE tenant_code = 'default-tenant' LIMIT 1))
WHERE username = 'admin' OR external_id = 'candidate-001';

INSERT INTO tenant_user_rel (tenant_id, user_id, is_default)
SELECT
    (SELECT id FROM tenants WHERE tenant_code = 'default-tenant'),
    (SELECT id FROM users WHERE username = 'admin'),
    1
WHERE NOT EXISTS (
    SELECT 1 FROM tenant_user_rel
    WHERE tenant_id = (SELECT id FROM tenants WHERE tenant_code = 'default-tenant')
      AND user_id = (SELECT id FROM users WHERE username = 'admin')
);

INSERT INTO tenant_user_rel (tenant_id, user_id, is_default)
SELECT
    (SELECT id FROM tenants WHERE tenant_code = 'default-tenant'),
    (SELECT id FROM users WHERE external_id = 'candidate-001'),
    1
WHERE NOT EXISTS (
    SELECT 1 FROM tenant_user_rel
    WHERE tenant_id = (SELECT id FROM tenants WHERE tenant_code = 'default-tenant')
      AND user_id = (SELECT id FROM users WHERE external_id = 'candidate-001')
);

INSERT INTO tenant_configs (tenant_id, config_code, config_name, config_value_json, status)
SELECT
    (SELECT id FROM tenants WHERE tenant_code = 'default-tenant'),
    'AI_PROVIDER_POLICY',
    '租户 AI Provider 策略',
    JSON_OBJECT('primaryProvider', 'openai', 'fallbackProviders', JSON_ARRAY('openai-response', 'gemini')),
    'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM tenant_configs
    WHERE tenant_id = (SELECT id FROM tenants WHERE tenant_code = 'default-tenant')
      AND config_code = 'AI_PROVIDER_POLICY'
);

INSERT INTO sys_user_role_rel (user_id, role_id)
SELECT
    (SELECT id FROM users WHERE username = 'admin'),
    (SELECT id FROM sys_roles WHERE role_code = 'ADMIN')
WHERE NOT EXISTS (
    SELECT 1 FROM sys_user_role_rel
    WHERE user_id = (SELECT id FROM users WHERE username = 'admin')
      AND role_id = (SELECT id FROM sys_roles WHERE role_code = 'ADMIN')
);

INSERT INTO sys_user_role_rel (user_id, role_id)
SELECT
    (SELECT id FROM users WHERE external_id = 'candidate-001'),
    (SELECT id FROM sys_roles WHERE role_code = 'CANDIDATE')
WHERE NOT EXISTS (
    SELECT 1 FROM sys_user_role_rel
    WHERE user_id = (SELECT id FROM users WHERE external_id = 'candidate-001')
      AND role_id = (SELECT id FROM sys_roles WHERE role_code = 'CANDIDATE')
);

INSERT INTO sys_role_permission_rel (role_id, permission_id)
SELECT
    (SELECT id FROM sys_roles WHERE role_code = 'ADMIN'),
    id
FROM sys_permissions
WHERE permission_code IN (
    'admin:question:manage',
    'admin:template:manage',
    'admin:prompt:manage',
    'admin:provider:manage',
    'admin:menu:manage',
    'admin:tenant:manage',
    'admin:user:manage',
    'admin:organization:manage',
    'admin:knowledge:manage',
    'admin:analytics:view',
    'admin:audit:view'
)
AND NOT EXISTS (
    SELECT 1
    FROM sys_role_permission_rel rel
    WHERE rel.role_id = (SELECT id FROM sys_roles WHERE role_code = 'ADMIN')
      AND rel.permission_id = sys_permissions.id
);

INSERT INTO sys_role_menu_rel (role_id, menu_id)
SELECT
    (SELECT id FROM sys_roles WHERE role_code = 'ADMIN'),
    id
FROM sys_menus
WHERE menu_code IN (
    'root-system',
    'menu-user',
    'menu-role',
    'menu-menu',
    'root-enterprise',
    'menu-organization',
    'menu-tenant'
)
AND NOT EXISTS (
    SELECT 1
    FROM sys_role_menu_rel rel
    WHERE rel.role_id = (SELECT id FROM sys_roles WHERE role_code = 'ADMIN')
      AND rel.menu_id = sys_menus.id
);

INSERT INTO sys_role_permission_rel (role_id, permission_id)
SELECT
    (SELECT id FROM sys_roles WHERE role_code = 'CANDIDATE'),
    id
FROM sys_permissions
WHERE permission_code IN (
    'candidate:interview:use',
    'candidate:history:view'
)
AND NOT EXISTS (
    SELECT 1
    FROM sys_role_permission_rel rel
    WHERE rel.role_id = (SELECT id FROM sys_roles WHERE role_code = 'CANDIDATE')
      AND rel.permission_id = sys_permissions.id
);
