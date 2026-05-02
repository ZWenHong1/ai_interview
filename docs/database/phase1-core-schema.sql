-- Phase 1 Core Schema
-- 设计目标：先支撑候选人模拟面试、消息历史、结构化评分、报告归档、Provider/TTS 配置。
-- CTO 原则：字段先稳定表达业务事实，不急着把所有企业管理能力一次性塞进来。

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户主键；Phase 1 先服务候选人，Phase 2/3 再扩展企业与权限体系',
    external_id VARCHAR(64) NOT NULL UNIQUE COMMENT '外部用户标识；用于对接登录系统、企业账号或第三方身份源',
    display_name VARCHAR(80) NOT NULL COMMENT '用户展示名；用于历史记录、报告页和运营后台检索',
    email VARCHAR(160) NULL COMMENT '邮箱；用于后续登录、通知、企业账号绑定',
    role VARCHAR(32) NOT NULL DEFAULT 'CANDIDATE' COMMENT '用户角色；CANDIDATE/ADMIN/ENTERPRISE_ADMIN 等',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '用户状态；ACTIVE/DISABLED/DELETED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于审计和用户增长分析',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间；用于配置同步和审计追踪'
) COMMENT='用户表；Phase 1 保持轻量，后续可演进为企业用户与权限中心';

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

CREATE TABLE question_tags (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签主键；技能标签的标准化标识',
    tag_code VARCHAR(64) NOT NULL UNIQUE COMMENT '标签编码；例如 mysql-index、jvm-gc、spring-security',
    tag_name VARCHAR(80) NOT NULL COMMENT '标签名称；用于运营后台和报告展示',
    tag_group VARCHAR(80) NOT NULL COMMENT '标签分组；例如 language/framework/database/architecture',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于标签体系维护'
) COMMENT='题目标签表；用于技能画像、题目命中率和薄弱点分析';

CREATE TABLE question_tag_relations (
    question_id BIGINT NOT NULL COMMENT '题目 ID；关联 question_banks.id',
    tag_id BIGINT NOT NULL COMMENT '标签 ID；关联 question_tags.id',
    PRIMARY KEY (question_id, tag_id),
    CONSTRAINT fk_question_tag_question FOREIGN KEY (question_id) REFERENCES question_banks(id),
    CONSTRAINT fk_question_tag_tag FOREIGN KEY (tag_id) REFERENCES question_tags(id)
) COMMENT='题目与标签关系表；一个题目可覆盖多个技能点';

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

CREATE TABLE interview_session_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置主键；一场面试的运行时配置快照',
    session_id BIGINT NOT NULL UNIQUE COMMENT '会话 ID；关联 interview_sessions.id，保持一会话一配置',
    llm_provider_code VARCHAR(64) NOT NULL COMMENT 'LLM Provider 编码；例如 openai/azure/qwen/deepseek',
    model_name VARCHAR(120) NOT NULL COMMENT '模型名称；用于成本统计和问题复盘',
    voice_code VARCHAR(64) NULL COMMENT 'TTS 音色编码；关联 tts_voice_catalog.voice_code',
    asr_mode VARCHAR(64) NULL COMMENT 'ASR 模式；REALTIME/FILE/CLIENT_SIDE 等',
    follow_up_style VARCHAR(64) NOT NULL DEFAULT 'BALANCED' COMMENT '追问风格；STRICT/GENTLE/BALANCED/PRESSURE',
    speech_rate DECIMAL(4,2) NOT NULL DEFAULT 1.00 COMMENT '语速倍率；例如 0.80/1.00/1.20',
    locale VARCHAR(32) NOT NULL DEFAULT 'zh-CN' COMMENT '语言地区；用于多语种和口音配置',
    config_json JSON NULL COMMENT '扩展配置 JSON；保留 provider 参数、温度、max_tokens 等',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于配置快照审计',
    CONSTRAINT fk_session_config_session FOREIGN KEY (session_id) REFERENCES interview_sessions(id)
) COMMENT='面试会话配置表；固定一次面试运行时的模型、语音和追问策略';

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

CREATE TABLE llm_provider_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Provider 配置主键；支撑多模型路由',
    provider_code VARCHAR(64) NOT NULL UNIQUE COMMENT 'Provider 编码；例如 openai/azure/qwen/deepseek',
    provider_name VARCHAR(120) NOT NULL COMMENT 'Provider 名称；用于后台展示',
    base_url VARCHAR(255) NULL COMMENT 'API Base URL；支持私有化或代理网关',
    default_model VARCHAR(120) NOT NULL COMMENT '默认模型；创建面试时的兜底模型',
    enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用；用于运营后台快速切换',
    priority INT NOT NULL DEFAULT 100 COMMENT '路由优先级；数字越小优先级越高',
    config_json JSON NULL COMMENT '扩展配置 JSON；保存限流、超时、温度等非敏感配置',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间；用于配置审计',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间；用于配置发布追踪'
) COMMENT='LLM Provider 配置表；支撑多 provider 兼容层和模型路由';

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
