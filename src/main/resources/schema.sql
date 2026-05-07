CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    external_id VARCHAR(64) NOT NULL UNIQUE,
    username VARCHAR(64) NULL UNIQUE,
    password_hash VARCHAR(255) NULL,
    display_name VARCHAR(80) NOT NULL,
    role VARCHAR(32) NOT NULL DEFAULT 'CANDIDATE',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    organization_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 users:
 1. 存储系统用户主数据。
 2. external_id 用作跨系统稳定标识。
 3. username 用于后台登录用户名，允许与 external_id 分离。
 4. password_hash 存储加密后的登录密码，不保存明文密码。
 5. role 保留为兼容字段，真正 RBAC 以 sys_user_role_rel 为准。
 6. organization_id 用于关联企业组织归属。
 7. status 作为账号启停状态字段。
 */

CREATE TABLE IF NOT EXISTS sys_roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_code VARCHAR(64) NOT NULL UNIQUE,
    role_name VARCHAR(120) NOT NULL,
    description_text TEXT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 sys_roles:
 1. 存储系统角色主数据。
 2. role_code 作为权限判断和代码配置中的稳定键。
 3. role_name 作为后台展示名称。
 4. description_text 用于描述角色职责范围。
 */

CREATE TABLE IF NOT EXISTS sys_permissions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    permission_code VARCHAR(64) NOT NULL UNIQUE,
    permission_name VARCHAR(120) NOT NULL,
    module_code VARCHAR(64) NOT NULL,
    description_text TEXT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 sys_permissions:
 1. 存储系统权限点主数据。
 2. permission_code 用作接口、按钮、菜单、数据范围的稳定权限标识。
 3. module_code 用于将权限归类到 auth / question / template / analytics 等模块。
 */

CREATE TABLE IF NOT EXISTS sys_user_role_rel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_user_role_rel UNIQUE (user_id, role_id),
    CONSTRAINT fk_sys_user_role_rel_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_sys_user_role_rel_role FOREIGN KEY (role_id) REFERENCES sys_roles(id)
);
/*
 sys_user_role_rel:
 1. 存储用户与角色的关联关系。
 2. 一个用户可以拥有多个角色。
 3. 这是企业级 RBAC 的用户授权主表。
 */

CREATE TABLE IF NOT EXISTS sys_role_permission_rel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_role_permission_rel UNIQUE (role_id, permission_id),
    CONSTRAINT fk_sys_role_permission_rel_role FOREIGN KEY (role_id) REFERENCES sys_roles(id),
    CONSTRAINT fk_sys_role_permission_rel_permission FOREIGN KEY (permission_id) REFERENCES sys_permissions(id)
);
/*
 sys_role_permission_rel:
 1. 存储角色与权限点的关联关系。
 2. 一个角色可以拥有多个权限点。
 3. 这是后台菜单控制、接口控制和细粒度授权的核心关系表。
 */

CREATE TABLE IF NOT EXISTS sys_menus (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id BIGINT NOT NULL DEFAULT 0,
    menu_code VARCHAR(64) NOT NULL UNIQUE,
    menu_name VARCHAR(120) NOT NULL,
    menu_type VARCHAR(32) NOT NULL,
    route_path VARCHAR(255) NOT NULL,
    route_name VARCHAR(120) NOT NULL,
    component_path VARCHAR(255) NULL,
    redirect_path VARCHAR(255) NULL,
    icon VARCHAR(64) NULL,
    permission_code VARCHAR(64) NULL,
    sort_order INT NOT NULL DEFAULT 100,
    hidden TINYINT(1) NOT NULL DEFAULT 0,
    keep_alive TINYINT(1) NOT NULL DEFAULT 0,
    always_show TINYINT(1) NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 sys_menus:
 1. 存储后台菜单、目录、按钮的统一主数据。
 2. parent_id 用于构建树形菜单；根节点统一使用 0。
 3. menu_code 是菜单稳定编码，用于角色绑定、初始化脚本和前端路由识别。
 4. menu_type 约定为 CATALOG / MENU / BUTTON，分别表示目录、页面菜单、按钮或动作节点。
 5. route_path / route_name / component_path / redirect_path 用于驱动前端动态路由。
 6. icon / hidden / keep_alive / always_show 对应前端菜单元信息。
 7. permission_code 允许将按钮菜单与细粒度权限点做稳定关联。
 8. sort_order 用于同级菜单排序，数字越小越靠前。
 */

CREATE TABLE IF NOT EXISTS sys_role_menu_rel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_role_menu_rel UNIQUE (role_id, menu_id),
    CONSTRAINT fk_sys_role_menu_rel_role FOREIGN KEY (role_id) REFERENCES sys_roles(id),
    CONSTRAINT fk_sys_role_menu_rel_menu FOREIGN KEY (menu_id) REFERENCES sys_menus(id)
);
/*
 sys_role_menu_rel:
 1. 存储角色与菜单的绑定关系。
 2. 这张表决定当前角色能看到哪些目录和页面菜单。
 3. 菜单可见性和 permission 按钮控制拆表管理，避免把导航和操作权限混为一谈。
 */

CREATE TABLE IF NOT EXISTS tenants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_code VARCHAR(64) NOT NULL UNIQUE,
    tenant_name VARCHAR(120) NOT NULL,
    package_name VARCHAR(64) NOT NULL,
    contact_name VARCHAR(80) NULL,
    contact_phone VARCHAR(32) NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    expires_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 tenants:
 1. 存储租户主数据，是未来 SaaS 多租户隔离的顶层实体。
 2. tenant_code 是跨系统和配置中心使用的稳定租户编码。
 3. package_name 表示套餐或版本，用于后续做能力开关和计费分层。
 4. contact_name / contact_phone 用于租户商务和运维联系信息。
 5. expires_at 用于支持租户到期控制和续费策略。
 */

CREATE TABLE IF NOT EXISTS tenant_user_rel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    is_default TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_tenant_user_rel UNIQUE (tenant_id, user_id),
    CONSTRAINT fk_tenant_user_rel_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_tenant_user_rel_user FOREIGN KEY (user_id) REFERENCES users(id)
);
/*
 tenant_user_rel:
 1. 存储用户与租户的关联关系。
 2. 一个人理论上可被授权到多个租户，这张表是未来多租户管理员切换租户的基础。
 3. is_default 表示用户登录后优先进入的默认租户。
 */

CREATE TABLE IF NOT EXISTS tenant_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    config_code VARCHAR(64) NOT NULL,
    config_name VARCHAR(120) NOT NULL,
    config_value_json JSON NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_tenant_configs UNIQUE (tenant_id, config_code),
    CONSTRAINT fk_tenant_configs_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);
/*
 tenant_configs:
 1. 存储租户级配置项。
 2. config_code 是租户配置的稳定键，例如 AI_PROVIDER_POLICY / RAG_SWITCH / BRAND_THEME。
 3. config_value_json 允许保存结构化配置，避免为每个租户选项单独建表。
 4. status 用于配置发布、停用和灰度控制。
 */

SET @users_tenant_id_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'tenant_id'
);
SET @users_tenant_id_sql = IF(
    @users_tenant_id_column_exists = 0,
    'ALTER TABLE users ADD COLUMN tenant_id BIGINT NULL COMMENT ''用户默认租户 ID；用于后台和未来 SaaS 隔离入口''',
    'SELECT 1'
);
PREPARE users_tenant_id_stmt FROM @users_tenant_id_sql;
EXECUTE users_tenant_id_stmt;
DEALLOCATE PREPARE users_tenant_id_stmt;

SET @users_email_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'email'
);
SET @users_email_sql = IF(
    @users_email_column_exists = 0,
    'ALTER TABLE users ADD COLUMN email VARCHAR(160) NULL COMMENT ''邮箱；用于登录、通知和企业账号绑定''',
    'SELECT 1'
);
PREPARE users_email_stmt FROM @users_email_sql;
EXECUTE users_email_stmt;
DEALLOCATE PREPARE users_email_stmt;

SET @organizations_tenant_id_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'organizations'
      AND COLUMN_NAME = 'tenant_id'
);
SET @organizations_tenant_id_sql = IF(
    @organizations_tenant_id_column_exists = 0,
    'ALTER TABLE organizations ADD COLUMN tenant_id BIGINT NULL COMMENT ''所属租户 ID；用于未来实现一租户多组织''',
    'SELECT 1'
);
PREPARE organizations_tenant_id_stmt FROM @organizations_tenant_id_sql;
EXECUTE organizations_tenant_id_stmt;
DEALLOCATE PREPARE organizations_tenant_id_stmt;
/*
 users / organizations schema evolve:
 1. 先为 users 和 organizations 增加 tenant_id，作为未来多租户逐步落地的第一层入口。
 2. 当前不一次性给所有业务表补 tenant_id，是为了避免在主链路稳定阶段引入过大范围的兼容风险。
 3. 后续当 tenant 数据范围策略稳定后，再按业务表重要性逐批推进。
 */

CREATE TABLE IF NOT EXISTS interview_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    template_code VARCHAR(64) NOT NULL UNIQUE,
    template_name VARCHAR(120) NOT NULL,
    job_role VARCHAR(120) NOT NULL,
    seniority_level VARCHAR(64) NOT NULL,
    prompt_profile VARCHAR(64) NOT NULL DEFAULT 'default',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 interview_templates:
 1. 存储面试模板主数据。
 2. template_code 是前后端和配置中心的稳定引用键。
 3. job_role / seniority_level 用于模板筛选与 Prompt 编排。
 */

SET @interview_templates_tenant_id_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'interview_templates'
      AND COLUMN_NAME = 'tenant_id'
);
SET @interview_templates_tenant_id_sql = IF(
    @interview_templates_tenant_id_column_exists = 0,
    'ALTER TABLE interview_templates ADD COLUMN tenant_id BIGINT NULL COMMENT ''所属租户 ID；用于模板按租户隔离''',
    'SELECT 1'
);
PREPARE interview_templates_tenant_id_stmt FROM @interview_templates_tenant_id_sql;
EXECUTE interview_templates_tenant_id_stmt;
DEALLOCATE PREPARE interview_templates_tenant_id_stmt;

SET @interview_templates_strategy_json_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'interview_templates'
      AND COLUMN_NAME = 'strategy_json'
);
SET @interview_templates_strategy_json_sql = IF(
    @interview_templates_strategy_json_column_exists = 0,
    'ALTER TABLE interview_templates ADD COLUMN strategy_json JSON NOT NULL COMMENT ''面试策略 JSON；描述固定题、动态追问、评分维度和题量''',
    'SELECT 1'
);
PREPARE interview_templates_strategy_json_stmt FROM @interview_templates_strategy_json_sql;
EXECUTE interview_templates_strategy_json_stmt;
DEALLOCATE PREPARE interview_templates_strategy_json_stmt;

CREATE TABLE IF NOT EXISTS llm_provider_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    provider_code VARCHAR(64) NOT NULL UNIQUE,
    provider_name VARCHAR(120) NOT NULL,
    default_model VARCHAR(120) NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    priority INT NOT NULL DEFAULT 100,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 llm_provider_configs:
 1. 存储模型 Provider 配置目录。
 2. provider_code 用于 AI 网关路由。
 3. default_model 是当前 Provider 的默认模型选择。
 4. enabled / priority 支撑后台启停和优先级控制。
 */

SET @llm_provider_base_url_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'llm_provider_configs'
      AND COLUMN_NAME = 'base_url'
);
SET @llm_provider_base_url_sql = IF(
    @llm_provider_base_url_column_exists = 0,
    'ALTER TABLE llm_provider_configs ADD COLUMN base_url VARCHAR(255) NULL COMMENT ''Provider 基础地址；用于 OpenAI / OpenAI-Response / Gemini 等不同协议路由''',
    'SELECT 1'
);
PREPARE llm_provider_base_url_stmt FROM @llm_provider_base_url_sql;
EXECUTE llm_provider_base_url_stmt;
DEALLOCATE PREPARE llm_provider_base_url_stmt;

SET @llm_provider_config_json_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'llm_provider_configs'
      AND COLUMN_NAME = 'config_json'
);
SET @llm_provider_config_json_sql = IF(
    @llm_provider_config_json_column_exists = 0,
    'ALTER TABLE llm_provider_configs ADD COLUMN config_json JSON NULL COMMENT ''Provider 扩展配置 JSON；用于保存超时、重试、日志开关等非敏感参数''',
    'SELECT 1'
);
PREPARE llm_provider_config_json_stmt FROM @llm_provider_config_json_sql;
EXECUTE llm_provider_config_json_stmt;
DEALLOCATE PREPARE llm_provider_config_json_stmt;
/*
 llm_provider_configs schema evolve:
 1. base_url 用于支持多 Provider 协议路由，避免把地址写死在代码里。
 2. config_json 用于保存 timeoutSeconds、maxAttempts、logRequests 等可扩展非敏感策略。
 3. 使用 IF NOT EXISTS 保证已存在环境可以安全重复执行，不破坏现有数据。
 */

CREATE TABLE IF NOT EXISTS tts_voice_catalog (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    voice_code VARCHAR(64) NOT NULL UNIQUE,
    voice_name VARCHAR(120) NOT NULL,
    provider_code VARCHAR(64) NOT NULL,
    locale VARCHAR(32) NOT NULL,
    gender VARCHAR(32) NULL,
    accent VARCHAR(64) NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 tts_voice_catalog:
 1. 存储语音合成音色目录。
 2. locale / gender / accent 用于前端选择和后台配置。
 */

CREATE TABLE IF NOT EXISTS interview_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_no VARCHAR(64) NOT NULL UNIQUE,
    candidate_id BIGINT NOT NULL,
    template_id BIGINT NOT NULL,
    status VARCHAR(32) NOT NULL,
    started_at TIMESTAMP NULL,
    ended_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_interview_sessions_candidate FOREIGN KEY (candidate_id) REFERENCES users(id),
    CONSTRAINT fk_interview_sessions_template FOREIGN KEY (template_id) REFERENCES interview_templates(id)
);
/*
 interview_sessions:
 1. 存储面试会话主记录。
 2. session_no 为对外展示和接口传输的稳定编号。
 3. candidate_id / template_id 关联用户与模板。
 4. status / started_at / ended_at 描述面试生命周期。
 */

CREATE TABLE IF NOT EXISTS interview_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_no VARCHAR(64) NOT NULL UNIQUE,
    session_id BIGINT NOT NULL,
    sequence_no INT NOT NULL,
    speaker VARCHAR(32) NOT NULL,
    content TEXT NOT NULL,
    provider_trace_id VARCHAR(120) NULL,
    latency_ms INT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_interview_messages_session FOREIGN KEY (session_id) REFERENCES interview_sessions(id),
    CONSTRAINT uk_interview_messages_sequence UNIQUE (session_id, sequence_no)
);
/*
 interview_messages:
 1. 存储一场面试中的所有消息。
 2. message_no 是对外消息编号。
 3. sequence_no 保证同一会话内消息顺序稳定。
 4. provider_trace_id / latency_ms 记录模型调用追踪与耗时。
 */

CREATE TABLE IF NOT EXISTS interview_reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    report_no VARCHAR(64) NOT NULL UNIQUE,
    session_id BIGINT NOT NULL UNIQUE,
    overall_score DECIMAL(5, 2) NOT NULL,
    overall_level VARCHAR(32) NOT NULL,
    summary TEXT NOT NULL,
    strengths_text TEXT NOT NULL,
    weaknesses_text TEXT NOT NULL,
    markdown_report TEXT NOT NULL,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_interview_reports_session FOREIGN KEY (session_id) REFERENCES interview_sessions(id)
);
/*
 interview_reports:
 1. 存储面试报告主记录。
 2. 一个 session_id 只对应一条最终报告。
 3. strengths_text / weaknesses_text 当前以分隔文本形式存储，后续可升级 JSON。
 */

CREATE TABLE IF NOT EXISTS score_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    report_id BIGINT NOT NULL,
    dimension_code VARCHAR(64) NOT NULL,
    dimension_name VARCHAR(80) NOT NULL,
    score DECIMAL(5, 2) NOT NULL,
    evidence TEXT NULL,
    suggestion TEXT NULL,
    CONSTRAINT fk_score_items_report FOREIGN KEY (report_id) REFERENCES interview_reports(id)
);
/*
 score_items:
 1. 存储报告下的分维度评分项。
 2. dimension_code 作为前端图表和分析聚合字段。
 */

CREATE TABLE IF NOT EXISTS organizations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    org_code VARCHAR(64) NOT NULL UNIQUE,
    org_name VARCHAR(120) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 organizations:
 1. 存储企业组织主数据。
 2. org_code 为企业或部门稳定编码。
 3. org_name 为后台展示名称。
 */

CREATE TABLE IF NOT EXISTS question_banks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_code VARCHAR(64) NOT NULL UNIQUE,
    job_role VARCHAR(120) NOT NULL,
    difficulty VARCHAR(32) NOT NULL,
    question_type VARCHAR(32) NOT NULL,
    content TEXT NOT NULL,
    reference_answer TEXT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 question_banks:
 1. 存储题库题目主数据。
 2. question_code 用作后台管理与导入导出的稳定主键。
 3. question_type / difficulty 支撑模板选题与后台筛选。
 */

SET @question_banks_tenant_id_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'question_banks'
      AND COLUMN_NAME = 'tenant_id'
);
SET @question_banks_tenant_id_sql = IF(
    @question_banks_tenant_id_column_exists = 0,
    'ALTER TABLE question_banks ADD COLUMN tenant_id BIGINT NULL COMMENT ''所属租户 ID；用于题库按租户隔离''',
    'SELECT 1'
);
PREPARE question_banks_tenant_id_stmt FROM @question_banks_tenant_id_sql;
EXECUTE question_banks_tenant_id_stmt;
DEALLOCATE PREPARE question_banks_tenant_id_stmt;

SET @question_banks_evaluation_points_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'question_banks'
      AND COLUMN_NAME = 'evaluation_points'
);
SET @question_banks_evaluation_points_sql = IF(
    @question_banks_evaluation_points_column_exists = 0,
    'ALTER TABLE question_banks ADD COLUMN evaluation_points JSON NULL COMMENT ''评分要点 JSON；用于结构化评分和报告生成''',
    'SELECT 1'
);
PREPARE question_banks_evaluation_points_stmt FROM @question_banks_evaluation_points_sql;
EXECUTE question_banks_evaluation_points_stmt;
DEALLOCATE PREPARE question_banks_evaluation_points_stmt;

CREATE TABLE IF NOT EXISTS prompt_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    prompt_code VARCHAR(64) NOT NULL UNIQUE,
    prompt_name VARCHAR(120) NOT NULL,
    prompt_type VARCHAR(64) NOT NULL,
    content TEXT NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 prompt_configs:
 1. 存储 Prompt 配置主数据。
 2. prompt_type 区分 FOLLOW_UP / REPORT 等不同用途。
 3. content 为当前可编辑 Prompt 文本。
 */

SET @prompt_configs_tenant_id_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'prompt_configs'
      AND COLUMN_NAME = 'tenant_id'
);
SET @prompt_configs_tenant_id_sql = IF(
    @prompt_configs_tenant_id_column_exists = 0,
    'ALTER TABLE prompt_configs ADD COLUMN tenant_id BIGINT NULL COMMENT ''所属租户 ID；用于 Prompt 配置按租户隔离''',
    'SELECT 1'
);
PREPARE prompt_configs_tenant_id_stmt FROM @prompt_configs_tenant_id_sql;
EXECUTE prompt_configs_tenant_id_stmt;
DEALLOCATE PREPARE prompt_configs_tenant_id_stmt;

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    operator_username VARCHAR(64) NOT NULL,
    operator_role VARCHAR(32) NOT NULL,
    action_type VARCHAR(64) NOT NULL,
    target_type VARCHAR(64) NOT NULL,
    target_id VARCHAR(64) NOT NULL,
    detail TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
/*
 audit_logs:
 1. 存储后台操作审计日志。
 2. operator_username / operator_role 记录操作者身份。
 3. action_type / target_type / target_id 记录操作对象。
 4. detail 记录业务上下文。
 */

CREATE TABLE IF NOT EXISTS embedding_documents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    document_code VARCHAR(64) NOT NULL UNIQUE,
    document_type VARCHAR(64) NOT NULL,
    title VARCHAR(255) NOT NULL,
    source_uri VARCHAR(512) NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 embedding_documents:
 1. 存储需要做向量检索的原始文档主记录。
 2. document_code 是文档稳定编码，供导入任务和检索结果关联使用。
 3. document_type 用于区分 resume / jd / knowledge / question 等来源。
 4. source_uri 用于记录对象存储地址、文件路径或原始来源链接。
 */

SET @embedding_documents_template_code_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'embedding_documents'
      AND COLUMN_NAME = 'template_code'
);
SET @embedding_documents_template_code_sql = IF(
    @embedding_documents_template_code_column_exists = 0,
    'ALTER TABLE embedding_documents ADD COLUMN template_code VARCHAR(64) NULL COMMENT ''模板编码；用于按模板过滤知识源''',
    'SELECT 1'
);
PREPARE embedding_documents_template_code_stmt FROM @embedding_documents_template_code_sql;
EXECUTE embedding_documents_template_code_stmt;
DEALLOCATE PREPARE embedding_documents_template_code_stmt;

SET @embedding_documents_job_role_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'embedding_documents'
      AND COLUMN_NAME = 'job_role'
);
SET @embedding_documents_job_role_sql = IF(
    @embedding_documents_job_role_column_exists = 0,
    'ALTER TABLE embedding_documents ADD COLUMN job_role VARCHAR(120) NULL COMMENT ''岗位编码或岗位名；用于按岗位过滤知识源''',
    'SELECT 1'
);
PREPARE embedding_documents_job_role_stmt FROM @embedding_documents_job_role_sql;
EXECUTE embedding_documents_job_role_stmt;
DEALLOCATE PREPARE embedding_documents_job_role_stmt;

SET @embedding_documents_tags_json_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'embedding_documents'
      AND COLUMN_NAME = 'tags_json'
);
SET @embedding_documents_tags_json_sql = IF(
    @embedding_documents_tags_json_column_exists = 0,
    'ALTER TABLE embedding_documents ADD COLUMN tags_json JSON NULL COMMENT ''标签 JSON；用于按标签过滤知识源''',
    'SELECT 1'
);
PREPARE embedding_documents_tags_json_stmt FROM @embedding_documents_tags_json_sql;
EXECUTE embedding_documents_tags_json_stmt;
DEALLOCATE PREPARE embedding_documents_tags_json_stmt;

SET @embedding_documents_tenant_id_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'embedding_documents'
      AND COLUMN_NAME = 'tenant_id'
);
SET @embedding_documents_tenant_id_sql = IF(
    @embedding_documents_tenant_id_column_exists = 0,
    'ALTER TABLE embedding_documents ADD COLUMN tenant_id BIGINT NULL COMMENT ''所属租户 ID；用于知识文档按租户隔离''',
    'SELECT 1'
);
PREPARE embedding_documents_tenant_id_stmt FROM @embedding_documents_tenant_id_sql;
EXECUTE embedding_documents_tenant_id_stmt;
DEALLOCATE PREPARE embedding_documents_tenant_id_stmt;
/*
 embedding_documents schema evolve:
 1. template_code 支持将知识源绑定到特定模板。
 2. job_role 支持按岗位隔离召回范围。
 3. tags_json 支持按场景、级别、主题做多标签过滤。
 4. tenant_id 支持知识文档按租户隔离，避免不同企业之间共享私有知识。
 */

CREATE TABLE IF NOT EXISTS knowledge_chunks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chunk_code VARCHAR(64) NOT NULL UNIQUE,
    document_id BIGINT NOT NULL,
    chunk_index INT NOT NULL,
    chunk_text TEXT NOT NULL,
    metadata_json TEXT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_knowledge_chunks_document FOREIGN KEY (document_id) REFERENCES embedding_documents(id)
);
/*
 knowledge_chunks:
 1. 存储被切分后的知识块元数据。
 2. 真正的向量索引放在 Elasticsearch 中，这张表只保存业务侧主数据和文本事实。
 3. chunk_index 用于还原原始文档顺序。
 4. metadata_json 用于保存标签、来源、版本等扩展信息。
 */

CREATE TABLE IF NOT EXISTS interview_session_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id BIGINT NOT NULL,
    provider_code VARCHAR(64) NULL,
    model_name VARCHAR(120) NULL,
    custom_system_prompt TEXT NULL,
    custom_follow_up_prompt TEXT NULL,
    max_follow_up_count INT DEFAULT 10,
    time_limit_minutes INT DEFAULT 30,
    scoring_dimensions TEXT NULL,
    enable_tts TINYINT(1) DEFAULT 0,
    enable_asr TINYINT(1) DEFAULT 0,
    tts_voice_id VARCHAR(64) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_session_configs_session FOREIGN KEY (session_id) REFERENCES interview_sessions(id)
);
/*
 interview_session_configs:
 1. 存储面试会话的独立配置。
 2. 支持不同岗位、不同级别的定制化面试。
 3. enable_tts / enable_asr 控制语音能力开关。
 */

CREATE TABLE IF NOT EXISTS prompt_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    template_code VARCHAR(64) NOT NULL UNIQUE,
    template_name VARCHAR(120) NOT NULL,
    category VARCHAR(64) NOT NULL,
    system_prompt TEXT NOT NULL,
    user_prompt_template TEXT NOT NULL,
    version INT NOT NULL DEFAULT 1,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
/*
 prompt_templates:
 1. 存储可动态加载的 Prompt 模板。
 2. 支持版本管理，方便回滚和 A/B 测试。
 3. category 用于区分 FOLLOW_UP / REPORT / ASR 等不同用途。
 */

CREATE TABLE IF NOT EXISTS interview_recordings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id BIGINT NOT NULL,
    recording_type VARCHAR(32) NOT NULL,
    file_url VARCHAR(512) NOT NULL,
    file_size BIGINT NULL,
    duration_seconds INT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'UPLOADING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_recordings_session FOREIGN KEY (session_id) REFERENCES interview_sessions(id)
);
/*
 interview_recordings:
 1. 存储面试录制文件元数据。
 2. 录制文件存储在对象存储（OSS/S3），数据库只保存元数据。
 3. recording_type 区分 AUDIO / VIDEO。
 */

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    channel VARCHAR(32) NOT NULL,
    template_code VARCHAR(64) NULL,
    subject VARCHAR(255) NULL,
    content TEXT NOT NULL,
    recipient_email VARCHAR(128) NULL,
    recipient_phone VARCHAR(32) NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    error_message TEXT NULL,
    sent_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id)
);
/*
 notifications:
 1. 存储通知发送记录。
 2. channel 支持 EMAIL / SMS / IN_APP 等多种渠道。
 3. status 记录 PENDING / SENT / FAILED 等状态。
 */
