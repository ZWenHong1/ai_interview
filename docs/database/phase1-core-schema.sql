-- ============================================================
-- AI 面试系统 - 完整数据库 Schema
-- 设计目标：支撑候选人模拟面试、消息历史、结构化评分、报告归档、
--           Provider/TTS 配置、多租户、RBAC、知识库、录制、通知、审计。
-- CTO 原则：字段先稳定表达业务事实，不急着把所有企业管理能力一次性塞进来。
-- ============================================================

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户主键；Phase 1 先服务候选人，Phase 2/3 再扩展企业与权限体系',
    external_id VARCHAR(64) NOT NULL UNIQUE COMMENT '外部用户标识；用于对接登录系统、企业账号或第三方身份源',
    username VARCHAR(80) NOT NULL UNIQUE COMMENT '用户名；用于登录和身份标识',
    password_hash VARCHAR(255) NULL COMMENT '密码哈希；bcrypt 加密存储',
    display_name VARCHAR(80) NOT NULL COMMENT '用户展示名；用于历史记录、报告页和运营后台检索',
    email VARCHAR(160) NULL COMMENT '邮箱；用于后续登录、通知、企业账号绑定',
    role VARCHAR(32) NOT NULL DEFAULT 'CANDIDATE' COMMENT '用户角色；CANDIDATE/ADMIN/ENTERPRISE_ADMIN 等',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '用户状态；ACTIVE/DISABLED/DELETED',
    organization_id BIGINT NULL COMMENT '所属组织 ID；关联 organizations.id',
    tenant_id BIGINT NULL COMMENT '所属租户 ID；关联 tenants.id',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于审计和用户增长分析',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间；用于配置同步和审计追踪',
    CONSTRAINT fk_user_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
) COMMENT='用户表；支撑登录、角色、租户和组织归属';

-- ------------------------------------------------------------
-- 2. 租户表
-- ------------------------------------------------------------
CREATE TABLE tenants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '租户主键；多租户隔离的核心标识',
    tenant_code VARCHAR(64) NOT NULL UNIQUE COMMENT '租户编码；用于代码和配置引用',
    tenant_name VARCHAR(120) NOT NULL COMMENT '租户名称；用于后台展示',
    package_name VARCHAR(64) NULL COMMENT '套餐名称；用于功能权限控制',
    contact_name VARCHAR(80) NULL COMMENT '联系人姓名',
    contact_phone VARCHAR(32) NULL COMMENT '联系电话',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '租户状态；ACTIVE/DISABLED/EXPIRED',
    expires_at DATETIME(3) NULL COMMENT '过期时间；用于套餐到期控制',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间'
) COMMENT='租户表；支撑多租户数据隔离和套餐管理';

-- ------------------------------------------------------------
-- 3. 租户配置表
-- ------------------------------------------------------------
CREATE TABLE tenant_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置主键',
    tenant_id BIGINT NOT NULL COMMENT '租户 ID；关联 tenants.id',
    config_code VARCHAR(64) NOT NULL COMMENT '配置编码；如 AI_PROVIDER_POLICY / PROMPT_POLICY / KNOWLEDGE_POLICY',
    config_name VARCHAR(120) NULL COMMENT '配置名称；用于后台展示',
    config_value_json JSON NULL COMMENT '配置值 JSON；结构化存储策略内容',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '配置状态；ACTIVE/DISABLED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    UNIQUE KEY uk_tenant_config_code (tenant_id, config_code),
    CONSTRAINT fk_tenant_config_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
) COMMENT='租户配置表；支撑租户级 AI 策略、Prompt 策略、知识库策略';

-- ------------------------------------------------------------
-- 4. 租户用户关系表
-- ------------------------------------------------------------
CREATE TABLE tenant_user_rel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关系主键',
    tenant_id BIGINT NOT NULL COMMENT '租户 ID；关联 tenants.id',
    user_id BIGINT NOT NULL COMMENT '用户 ID；关联 users.id',
    is_default TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否默认租户；1=是 0=否',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    UNIQUE KEY uk_tenant_user (tenant_id, user_id),
    CONSTRAINT fk_tur_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_tur_user FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT='租户用户关系表；一个用户可属于多个租户';

-- ------------------------------------------------------------
-- 5. 企业组织表
-- ------------------------------------------------------------
CREATE TABLE organizations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '组织主键',
    org_code VARCHAR(64) NOT NULL UNIQUE COMMENT '组织编码；用于代码引用',
    org_name VARCHAR(120) NOT NULL COMMENT '组织名称；用于后台展示',
    tenant_id BIGINT NOT NULL COMMENT '租户 ID；关联 tenants.id，实现租户级隔离',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '组织状态；ACTIVE/DISABLED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    CONSTRAINT fk_org_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
) COMMENT='企业组织表；支撑组织架构和部门管理';

-- ------------------------------------------------------------
-- 6. 系统角色表
-- ------------------------------------------------------------
CREATE TABLE sys_roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色主键',
    role_code VARCHAR(64) NOT NULL UNIQUE COMMENT '角色编码；如 SUPER_ADMIN / TENANT_ADMIN / INTERVIEWER',
    role_name VARCHAR(80) NOT NULL COMMENT '角色名称；用于后台展示',
    description_text VARCHAR(255) NULL COMMENT '角色描述',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '角色状态；ACTIVE/DISABLED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间'
) COMMENT='系统角色表；支撑 RBAC 权限体系';

-- ------------------------------------------------------------
-- 7. 系统权限表
-- ------------------------------------------------------------
CREATE TABLE sys_permissions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限主键',
    permission_code VARCHAR(64) NOT NULL UNIQUE COMMENT '权限编码；如 interview:create / report:view',
    permission_name VARCHAR(80) NOT NULL COMMENT '权限名称；用于后台展示',
    module_code VARCHAR(64) NULL COMMENT '模块编码；用于按模块分组展示',
    description_text VARCHAR(255) NULL COMMENT '权限描述',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '权限状态；ACTIVE/DISABLED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间'
) COMMENT='系统权限表；细粒度接口和功能权限';

-- ------------------------------------------------------------
-- 8. 系统菜单表
-- ------------------------------------------------------------
CREATE TABLE sys_menus (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单主键',
    parent_id BIGINT NULL DEFAULT 0 COMMENT '父菜单 ID；0 表示顶级菜单',
    menu_code VARCHAR(64) NOT NULL UNIQUE COMMENT '菜单编码；用于路由和权限关联',
    menu_name VARCHAR(80) NOT NULL COMMENT '菜单名称；用于侧边栏展示',
    menu_type VARCHAR(32) NOT NULL COMMENT '菜单类型；DIRECTORY/MENU/BUTTON',
    route_path VARCHAR(255) NULL COMMENT '前端路由路径',
    route_name VARCHAR(120) NULL COMMENT '前端路由名称',
    component_path VARCHAR(255) NULL COMMENT '前端组件路径',
    redirect_path VARCHAR(255) NULL COMMENT '重定向路径',
    icon VARCHAR(64) NULL COMMENT '菜单图标',
    permission_code VARCHAR(64) NULL COMMENT '关联权限编码；用于菜单级权限控制',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序号；数字越小越靠前',
    hidden TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否隐藏；1=隐藏 0=显示',
    keep_alive TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否缓存；1=缓存 0=不缓存',
    always_show TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否始终显示；1=始终 0=按子菜单数量',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '菜单状态；ACTIVE/DISABLED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间'
) COMMENT='系统菜单表；支撑后台动态路由和菜单权限联动';

-- ------------------------------------------------------------
-- 9. 角色权限关系表
-- ------------------------------------------------------------
CREATE TABLE sys_role_permission_rel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关系主键',
    role_id BIGINT NOT NULL COMMENT '角色 ID；关联 sys_roles.id',
    permission_id BIGINT NOT NULL COMMENT '权限 ID；关联 sys_permissions.id',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    CONSTRAINT fk_rpr_role FOREIGN KEY (role_id) REFERENCES sys_roles(id),
    CONSTRAINT fk_rpr_permission FOREIGN KEY (permission_id) REFERENCES sys_permissions(id)
) COMMENT='角色权限关系表；一个角色可拥有多个权限';

-- ------------------------------------------------------------
-- 10. 角色菜单关系表
-- ------------------------------------------------------------
CREATE TABLE sys_role_menu_rel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关系主键',
    role_id BIGINT NOT NULL COMMENT '角色 ID；关联 sys_roles.id',
    menu_id BIGINT NOT NULL COMMENT '菜单 ID；关联 sys_menus.id',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    UNIQUE KEY uk_role_menu (role_id, menu_id),
    CONSTRAINT fk_rmr_role FOREIGN KEY (role_id) REFERENCES sys_roles(id),
    CONSTRAINT fk_rmr_menu FOREIGN KEY (menu_id) REFERENCES sys_menus(id)
) COMMENT='角色菜单关系表；控制角色可见的后台菜单';

-- ------------------------------------------------------------
-- 11. 用户角色关系表
-- ------------------------------------------------------------
CREATE TABLE sys_user_role_rel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关系主键',
    user_id BIGINT NOT NULL COMMENT '用户 ID；关联 users.id',
    role_id BIGINT NOT NULL COMMENT '角色 ID；关联 sys_roles.id',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    CONSTRAINT fk_urr_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_urr_role FOREIGN KEY (role_id) REFERENCES sys_roles(id)
) COMMENT='用户角色关系表；一个用户可拥有多个角色';

-- ------------------------------------------------------------
-- 12. 面试模板表
-- ------------------------------------------------------------
CREATE TABLE interview_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '模板主键；一次面试会话必须绑定一个模板',
    template_code VARCHAR(64) NOT NULL UNIQUE COMMENT '模板编码；例如 java_backend_mid，用于代码和运营配置稳定引用',
    template_name VARCHAR(120) NOT NULL COMMENT '模板名称；用于候选人入口和运营后台展示',
    job_role VARCHAR(120) NOT NULL COMMENT '岗位方向；例如 Java 后端、前端工程师、产品经理',
    seniority_level VARCHAR(64) NOT NULL COMMENT '年限/级别；例如 junior/mid/senior/expert',
    strategy_json JSON NOT NULL COMMENT '面试策略 JSON；描述固定题、动态追问、评分维度和题量',
    prompt_profile VARCHAR(64) NOT NULL DEFAULT 'default' COMMENT 'Prompt 模板组；用于选择不同面试官风格和结构化输出策略',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '模板状态；ACTIVE/DRAFT/DISABLED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于模板版本管理',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间；用于运营发布追踪'
) COMMENT='面试模板表；承载岗位、年限、题目策略和 Prompt 组装入口';

-- ------------------------------------------------------------
-- 13. 题库表
-- ------------------------------------------------------------
CREATE TABLE question_banks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '题目主键；题库管理的最小业务单元',
    question_code VARCHAR(64) NOT NULL UNIQUE COMMENT '题目编码；便于导入导出和跨环境迁移',
    job_role VARCHAR(120) NOT NULL COMMENT '适用岗位；用于模板筛选和推荐',
    difficulty VARCHAR(32) NOT NULL COMMENT '难度；EASY/MEDIUM/HARD',
    question_type VARCHAR(32) NOT NULL COMMENT '题型；BASIC/SCENARIO/CODING/SYSTEM_DESIGN/BEHAVIOR',
    content TEXT NOT NULL COMMENT '题目正文；面试官提问的基础内容',
    reference_answer TEXT NULL COMMENT '参考答案；用于评分提示，不直接暴露给候选人',
    evaluation_points JSON NULL COMMENT '评分要点 JSON；用于结构化评分和报告生成',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '题目状态；ACTIVE/DRAFT/DISABLED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于内容运营追踪',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间；用于题库版本追踪'
) COMMENT='题库表；支撑固定题、动态抽题和岗位题库运营';

-- ------------------------------------------------------------
-- 14. 题目标签表
-- ------------------------------------------------------------
CREATE TABLE question_tags (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签主键；技能标签的标准化标识',
    tag_code VARCHAR(64) NOT NULL UNIQUE COMMENT '标签编码；例如 mysql-index、jvm-gc、spring-security',
    tag_name VARCHAR(80) NOT NULL COMMENT '标签名称；用于运营后台和报告展示',
    tag_group VARCHAR(80) NOT NULL COMMENT '标签分组；例如 language/framework/database/architecture',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于标签体系维护'
) COMMENT='题目标签表；用于技能画像、题目命中率和薄弱点分析';

-- ------------------------------------------------------------
-- 15. 题目与标签关系表
-- ------------------------------------------------------------
CREATE TABLE question_tag_relations (
    question_id BIGINT NOT NULL COMMENT '题目 ID；关联 question_banks.id',
    tag_id BIGINT NOT NULL COMMENT '标签 ID；关联 question_tags.id',
    PRIMARY KEY (question_id, tag_id),
    CONSTRAINT fk_question_tag_question FOREIGN KEY (question_id) REFERENCES question_banks(id),
    CONSTRAINT fk_question_tag_tag FOREIGN KEY (tag_id) REFERENCES question_tags(id)
) COMMENT='题目与标签关系表；一个题目可覆盖多个技能点';

-- ------------------------------------------------------------
-- 16. 面试会话表
-- ------------------------------------------------------------
CREATE TABLE interview_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会话主键；面试主链路的聚合根 ID',
    session_no VARCHAR(64) NOT NULL UNIQUE COMMENT '会话编号；对外展示和排查问题时使用',
    candidate_id BIGINT NOT NULL COMMENT '候选人用户 ID；关联 users.id',
    template_id BIGINT NOT NULL COMMENT '面试模板 ID；关联 interview_templates.id',
    status VARCHAR(32) NOT NULL DEFAULT 'CREATED' COMMENT '会话状态；CREATED/IN_PROGRESS/PAUSED/ENDED',
    started_at DATETIME(3) NULL COMMENT '开始时间；用于面试耗时统计',
    ended_at DATETIME(3) NULL COMMENT '结束时间；用于完成率、平均时长和报告归档',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于最近记录排序',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间；用于状态同步',
    CONSTRAINT fk_session_candidate FOREIGN KEY (candidate_id) REFERENCES users(id),
    CONSTRAINT fk_session_template FOREIGN KEY (template_id) REFERENCES interview_templates(id),
    INDEX idx_session_candidate_created (candidate_id, created_at),
    INDEX idx_session_status_updated (status, updated_at)
) COMMENT='面试会话表；记录一次候选人模拟面试的生命周期';

-- ------------------------------------------------------------
-- 17. 面试会话配置表
-- ------------------------------------------------------------
CREATE TABLE interview_session_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置主键；一场面试的运行时配置快照',
    session_id BIGINT NOT NULL UNIQUE COMMENT '会话 ID；关联 interview_sessions.id，保持一会话一配置',
    provider_code VARCHAR(64) NOT NULL COMMENT 'LLM Provider 编码；例如 openai/azure/qwen/deepseek',
    model_name VARCHAR(120) NOT NULL COMMENT '模型名称；用于成本统计和问题复盘',
    custom_system_prompt TEXT NULL COMMENT '自定义系统 Prompt；覆盖默认面试官角色设定',
    custom_follow_up_prompt TEXT NULL COMMENT '自定义追问 Prompt；覆盖默认追问策略',
    max_follow_up_count INT NULL COMMENT '最大追问次数；限制单题追问轮数',
    time_limit_minutes INT NULL COMMENT '面试时间限制（分钟）；0 或 null 表示不限时',
    scoring_dimensions JSON NULL COMMENT '评分维度配置 JSON；定义评分项和权重',
    enable_tts TINYINT(1) NULL DEFAULT 0 COMMENT '是否启用 TTS；1=启用 0=关闭',
    enable_asr TINYINT(1) NULL DEFAULT 0 COMMENT '是否启用 ASR；1=启用 0=关闭',
    tts_voice_id VARCHAR(64) NULL COMMENT 'TTS 音色 ID；关联 tts_voice_catalog.voice_code',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于配置快照审计',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    CONSTRAINT fk_session_config_session FOREIGN KEY (session_id) REFERENCES interview_sessions(id)
) COMMENT='面试会话配置表；固定一次面试运行时的模型、语音和追问策略';

-- ------------------------------------------------------------
-- 18. 面试消息表
-- ------------------------------------------------------------
CREATE TABLE interview_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息主键；每轮问答或系统事件的持久化记录',
    session_id BIGINT NOT NULL COMMENT '会话 ID；关联 interview_sessions.id',
    sequence_no INT NOT NULL COMMENT '消息序号；保证对话顺序稳定，不依赖创建时间排序',
    speaker VARCHAR(32) NOT NULL COMMENT '说话人；AI_INTERVIEWER/CANDIDATE/SYSTEM',
    content MEDIUMTEXT NOT NULL COMMENT '消息正文；保存候选人回答、AI 提问或系统事件',
    question_id BIGINT NULL COMMENT '题目 ID；命中题库时关联 question_banks.id，动态追问可为空',
    provider_trace_id VARCHAR(120) NULL COMMENT 'Provider 调用追踪 ID；用于定位模型输出问题',
    latency_ms INT NULL COMMENT '本轮响应耗时毫秒；用于模型和语音性能统计',
    token_usage_json JSON NULL COMMENT 'Token 使用明细；用于成本核算和模型调用统计',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于审计和回放',
    CONSTRAINT fk_message_session FOREIGN KEY (session_id) REFERENCES interview_sessions(id),
    CONSTRAINT fk_message_question FOREIGN KEY (question_id) REFERENCES question_banks(id),
    UNIQUE KEY uk_message_session_sequence (session_id, sequence_no),
    INDEX idx_message_session_created (session_id, created_at)
) COMMENT='面试消息表；完整保存一场面试的多轮交互过程';

-- ------------------------------------------------------------
-- 19. 面试报告表
-- ------------------------------------------------------------
CREATE TABLE interview_reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报告主键；一次面试通常生成一份最终报告',
    session_id BIGINT NOT NULL UNIQUE COMMENT '会话 ID；关联 interview_sessions.id',
    overall_score DECIMAL(5,2) NOT NULL COMMENT '总分；统一使用 0-100 分便于展示和统计',
    overall_level VARCHAR(32) NOT NULL COMMENT '能力等级；例如 WEAK/PASS/GOOD/EXCELLENT',
    summary TEXT NOT NULL COMMENT '总结；给候选人的整体反馈',
    strengths JSON NULL COMMENT '优势点 JSON；数组结构，便于前端展示',
    weaknesses JSON NULL COMMENT '薄弱点 JSON；数组结构，便于训练路径推荐',
    markdown_report MEDIUMTEXT NOT NULL COMMENT 'Markdown 报告；用于详情页、导出和归档',
    generated_by VARCHAR(64) NOT NULL COMMENT '报告生成来源；例如 llm-provider-code 或 system-rule',
    generated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '生成时间；用于报告版本和审计',
    CONSTRAINT fk_report_session FOREIGN KEY (session_id) REFERENCES interview_sessions(id)
) COMMENT='面试报告表；保存结构化评分、总结和 Markdown 报告';

-- ------------------------------------------------------------
-- 20. 评分项表
-- ------------------------------------------------------------
CREATE TABLE score_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评分项主键；报告下的单个能力维度',
    report_id BIGINT NOT NULL COMMENT '报告 ID；关联 interview_reports.id',
    dimension_code VARCHAR(64) NOT NULL COMMENT '维度编码；例如 communication/problem_solving/system_design',
    dimension_name VARCHAR(80) NOT NULL COMMENT '维度名称；用于报告展示',
    score DECIMAL(5,2) NOT NULL COMMENT '维度得分；统一 0-100 分',
    evidence TEXT NULL COMMENT '评分证据；引用候选人回答或 AI 观察',
    suggestion TEXT NULL COMMENT '改进建议；用于个性化练习',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于报告生成审计',
    CONSTRAINT fk_score_report FOREIGN KEY (report_id) REFERENCES interview_reports(id),
    INDEX idx_score_report_dimension (report_id, dimension_code)
) COMMENT='评分项表；承载结构化能力评估结果';

-- ------------------------------------------------------------
-- 21. LLM Provider 配置表
-- ------------------------------------------------------------
CREATE TABLE llm_provider_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Provider 配置主键；支撑多模型路由',
    provider_code VARCHAR(64) NOT NULL COMMENT 'Provider 编码；例如 openai/azure/qwen/deepseek',
    provider_name VARCHAR(120) NOT NULL COMMENT 'Provider 名称；用于后台展示',
    base_url VARCHAR(255) NULL COMMENT 'API Base URL；支持私有化或代理网关',
    default_model VARCHAR(120) NOT NULL COMMENT '默认模型；创建面试时的兜底模型',
    enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用；用于运营后台快速切换',
    priority INT NOT NULL DEFAULT 100 COMMENT '路由优先级；数字越小优先级越高',
    config_json JSON NULL COMMENT '扩展配置 JSON；保存限流、超时、温度等非敏感配置',
    tenant_id BIGINT NULL COMMENT '租户 ID；null 表示全局配置，非 null 表示租户级覆盖',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于配置审计',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间；用于配置发布追踪',
    UNIQUE KEY uk_provider_tenant (provider_code, tenant_id),
    CONSTRAINT fk_provider_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
) COMMENT='LLM Provider 配置表；支撑多 provider 兼容层和模型路由';

-- ------------------------------------------------------------
-- 22. TTS 音色目录表
-- ------------------------------------------------------------
CREATE TABLE tts_voice_catalog (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '音色主键；TTS 音色目录的稳定 ID',
    voice_code VARCHAR(64) NOT NULL UNIQUE COMMENT '音色编码；创建会话配置时引用',
    voice_name VARCHAR(120) NOT NULL COMMENT '音色名称；用于候选人选择和后台展示',
    provider_code VARCHAR(64) NOT NULL COMMENT 'TTS Provider 编码；用于路由到具体语音服务',
    locale VARCHAR(32) NOT NULL COMMENT '语言地区；例如 zh-CN/en-US',
    gender VARCHAR(32) NULL COMMENT '音色性别；MALE/FEMALE/NEUTRAL',
    accent VARCHAR(64) NULL COMMENT '口音或地区；例如 mainland/taiwan/us/british',
    sample_url VARCHAR(255) NULL COMMENT '试听地址；用于前端选择音色',
    enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用；用于后台上下架音色',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于音色目录维护',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间；用于配置同步'
) COMMENT='TTS 音色目录表；支撑语音配置、口音、语速和多语种扩展';

-- ------------------------------------------------------------
-- 23. 用户偏好表
-- ------------------------------------------------------------
CREATE TABLE user_preferences (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '偏好主键；保存用户个人配置',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户 ID；关联 users.id，一人一份默认偏好',
    default_template_id BIGINT NULL COMMENT '默认面试模板 ID；用于快速开始面试',
    default_voice_code VARCHAR(64) NULL COMMENT '默认音色编码；关联 tts_voice_catalog.voice_code',
    default_follow_up_style VARCHAR(64) NOT NULL DEFAULT 'BALANCED' COMMENT '默认追问风格；用于个性化练习',
    default_speech_rate DECIMAL(4,2) NOT NULL DEFAULT 1.00 COMMENT '默认语速倍率；用于候选人语音体验',
    preference_json JSON NULL COMMENT '扩展偏好 JSON；保存 UI、语言、练习目标等轻量配置',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于用户配置审计',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间；用于偏好同步',
    CONSTRAINT fk_preference_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_preference_template FOREIGN KEY (default_template_id) REFERENCES interview_templates(id)
) COMMENT='用户偏好表；保存候选人的默认模板、语音和追问偏好';

-- ------------------------------------------------------------
-- 24. 面试录制表
-- ------------------------------------------------------------
CREATE TABLE interview_recordings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '录制主键；面试音视频录制的元数据',
    session_id BIGINT NOT NULL COMMENT '会话 ID；关联 interview_sessions.id',
    recording_type VARCHAR(32) NOT NULL COMMENT '录制类型；AUDIO/VIDEO',
    file_url VARCHAR(500) NULL COMMENT '文件存储地址；对象存储 URL 或本地路径',
    file_size BIGINT NULL COMMENT '文件大小（字节）；用于存储配额统计',
    duration_seconds INT NULL COMMENT '录制时长（秒）；用于回放进度条',
    status VARCHAR(32) NOT NULL DEFAULT 'UPLOADING' COMMENT '录制状态；UPLOADING/READY/DELETED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    CONSTRAINT fk_recording_session FOREIGN KEY (session_id) REFERENCES interview_sessions(id),
    INDEX idx_recording_session (session_id)
) COMMENT='面试录制表；保存面试过程的音视频录制元数据';

-- ------------------------------------------------------------
-- 25. 通知表
-- ------------------------------------------------------------
CREATE TABLE notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知主键',
    user_id BIGINT NOT NULL COMMENT '用户 ID；关联 users.id',
    channel VARCHAR(32) NOT NULL COMMENT '通知渠道；EMAIL/SMS/IN_APP',
    template_code VARCHAR(64) NULL COMMENT '通知模板编码；用于统一管理通知内容',
    subject VARCHAR(255) NULL COMMENT '通知主题；用于邮件标题和站内信标题',
    content MEDIUMTEXT NOT NULL COMMENT '通知内容',
    recipient_email VARCHAR(160) NULL COMMENT '收件人邮箱；渠道为 EMAIL 时必填',
    recipient_phone VARCHAR(32) NULL COMMENT '收件人手机；渠道为 SMS 时必填',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '通知状态；PENDING/SENT/FAILED/READ',
    error_message TEXT NULL COMMENT '失败原因；发送失败时记录错误信息',
    sent_at DATETIME(3) NULL COMMENT '发送时间；用于送达追踪',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_notification_user_created (user_id, created_at)
) COMMENT='通知表；记录邮件、站内信、短信等多渠道通知';

-- ------------------------------------------------------------
-- 26. 审计日志表
-- ------------------------------------------------------------
CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '审计主键',
    operator_username VARCHAR(80) NULL COMMENT '操作人用户名',
    operator_role VARCHAR(64) NULL COMMENT '操作人角色',
    action_type VARCHAR(64) NOT NULL COMMENT '操作类型；CREATE/UPDATE/DELETE/LOGIN/EXPORT 等',
    target_type VARCHAR(64) NULL COMMENT '操作对象类型；USER/SESSION/REPORT/RECORDING 等',
    target_id VARCHAR(64) NULL COMMENT '操作对象 ID',
    detail TEXT NULL COMMENT '操作详情；用于审计回溯',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    INDEX idx_audit_action_type (action_type),
    INDEX idx_audit_target (target_type, target_id),
    INDEX idx_audit_created (created_at)
) COMMENT='审计日志表；记录关键操作的审计轨迹';

-- ------------------------------------------------------------
-- 27. Prompt 模板表
-- ------------------------------------------------------------
CREATE TABLE prompt_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Prompt 模板主键',
    template_code VARCHAR(64) NOT NULL UNIQUE COMMENT '模板编码；用于代码引用和渲染',
    template_name VARCHAR(120) NOT NULL COMMENT '模板名称；用于后台展示',
    category VARCHAR(64) NULL COMMENT '模板分类；如 INTERVIEW/FOLLOW_UP/REPORT',
    system_prompt MEDIUMTEXT NULL COMMENT '系统 Prompt；定义 AI 角色和行为约束',
    user_prompt_template MEDIUMTEXT NULL COMMENT '用户 Prompt 模板；支持 ${variable} 变量替换',
    version INT NOT NULL DEFAULT 1 COMMENT '版本号；用于回滚和 A/B 测试',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '模板状态；ACTIVE/DRAFT/DELETED',
    created_by BIGINT NULL COMMENT '创建人 ID；关联 users.id',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间'
) COMMENT='Prompt 模板表；支撑运营后台动态更新 Prompt，无需重启服务';

-- ------------------------------------------------------------
-- 28. Prompt 配置表（AI 模块管理）
-- ------------------------------------------------------------
CREATE TABLE prompt_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Prompt 配置主键',
    prompt_code VARCHAR(64) NOT NULL COMMENT '配置编码；用于代码引用',
    prompt_name VARCHAR(120) NOT NULL COMMENT '配置名称；用于后台展示',
    prompt_type VARCHAR(64) NOT NULL COMMENT '配置类型；如 INTERVIEW/FOLLOW_UP/REPORT/SCORING',
    content MEDIUMTEXT NOT NULL COMMENT 'Prompt 内容',
    tenant_id BIGINT NULL COMMENT '租户 ID；null 表示全局，非 null 表示租户级覆盖',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '配置状态；ACTIVE/DISABLED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    UNIQUE KEY uk_prompt_tenant (prompt_code, tenant_id),
    CONSTRAINT fk_prompt_config_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
) COMMENT='Prompt 配置表；AI 模块的 Prompt 管理，支持租户级覆盖';

-- ------------------------------------------------------------
-- 29. 知识文档表
-- ------------------------------------------------------------
CREATE TABLE embedding_documents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '知识文档主键',
    document_code VARCHAR(64) NOT NULL UNIQUE COMMENT '文档编码；用于唯一标识知识文档',
    document_type VARCHAR(64) NOT NULL COMMENT '文档类型；如 JD/RESUME/KNOWLEDGE_BASE/CUSTOM',
    title VARCHAR(255) NOT NULL COMMENT '文档标题；用于后台展示和检索',
    source_uri VARCHAR(500) NULL COMMENT '来源 URI；原始文档地址',
    tenant_id BIGINT NULL COMMENT '租户 ID；实现租户级知识隔离',
    template_code VARCHAR(64) NULL COMMENT '关联模板编码；用于按模板筛选知识',
    job_role VARCHAR(120) NULL COMMENT '适用岗位；用于按岗位筛选知识',
    tags_json JSON NULL COMMENT '标签 JSON；用于分类和过滤',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '文档状态；ACTIVE/DISABLED/DELETED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    CONSTRAINT fk_embedding_doc_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    INDEX idx_embedding_doc_tenant (tenant_id)
) COMMENT='知识文档表；RAG 知识库的元数据管理';

-- ------------------------------------------------------------
-- 30. 知识切片表
-- ------------------------------------------------------------
CREATE TABLE knowledge_chunks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '知识切片主键',
    chunk_code VARCHAR(64) NOT NULL UNIQUE COMMENT '切片编码；用于向量索引关联',
    document_id BIGINT NOT NULL COMMENT '文档 ID；关联 embedding_documents.id',
    chunk_index INT NOT NULL COMMENT '切片序号；保证文档内切片顺序',
    chunk_text MEDIUMTEXT NOT NULL COMMENT '切片文本；用于向量化和检索',
    metadata_json JSON NULL COMMENT '元数据 JSON；保存文档编码、标题、标签等',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '切片状态；ACTIVE/DELETED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    CONSTRAINT fk_chunk_document FOREIGN KEY (document_id) REFERENCES embedding_documents(id),
    INDEX idx_chunk_document (document_id)
) COMMENT='知识切片表；RAG 知识库的切片级管理，与向量索引一一对应';
