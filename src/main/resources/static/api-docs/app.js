const endpoints = [
    {
        group: "Auth",
        method: "POST",
        path: "/api/v1/auth/register",
        title: "用户注册",
        status: "Enterprise Base",
        description: "创建候选人账号并签发 JWT。",
        request: {
            username: "candidate002",
            password: "candidate123",
            displayName: "候选人002"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                accessToken: "jwt-token",
                tokenType: "Bearer",
                username: "candidate002",
                displayName: "候选人002",
                role: "CANDIDATE"
            }
        }
    },
    {
        group: "Auth",
        method: "POST",
        path: "/api/v1/auth/login",
        title: "用户登录",
        status: "Enterprise Base",
        description: "用户名密码登录并签发 JWT。",
        request: {
            username: "admin",
            password: "admin123"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                accessToken: "jwt-token",
                tokenType: "Bearer",
                username: "admin",
                displayName: "系统管理员",
                role: "ADMIN"
            }
        }
    },
    {
        group: "Auth",
        method: "GET",
        path: "/api/v1/auth/me",
        title: "当前用户信息",
        status: "Enterprise Base",
        description: "读取当前 JWT 用户信息。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                authenticated: true,
                username: "admin",
                displayName: "系统管理员",
                role: "ADMIN",
                authorities: ["ROLE_ADMIN", "admin:user:manage"]
            }
        }
    },
    {
        group: "RBAC",
        method: "GET",
        path: "/api/v1/admin/users?page=1&pageSize=10&keyword=&status=",
        title: "后台用户列表",
        status: "Enterprise Base",
        description: "分页读取后台用户列表，支持 keyword/status 筛选，需 ADMIN JWT。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: []
        }
    },
    {
        group: "RBAC",
        method: "GET",
        path: "/api/v1/admin/users/{id}",
        title: "后台用户详情",
        status: "Enterprise Base",
        description: "读取单个后台用户详情，需 ADMIN JWT。",
        pathParams: { id: "1" },
        request: {},
        response: { code: "SUCCESS", message: "success", data: { id: 1 } }
    },
    {
        group: "RBAC",
        method: "POST",
        path: "/api/v1/admin/users",
        title: "后台新增用户",
        status: "Enterprise Base",
        description: "新增后台用户并绑定角色，需 ADMIN JWT。",
        request: {
            username: "ops01",
            displayName: "运营同学",
            password: "ops123456",
            status: "ACTIVE",
            roleCodes: ["ADMIN"]
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                id: 1
            }
        }
    },
    {
        group: "RBAC",
        method: "PATCH",
        path: "/api/v1/admin/users/status",
        title: "批量更新用户状态",
        status: "Enterprise Base",
        description: "批量启用或禁用用户，需 ADMIN JWT。",
        request: { ids: [1, 2], status: "ACTIVE" },
        response: { code: "SUCCESS", message: "success", data: { updated: true, ids: [1, 2] } }
    },
    {
        group: "RBAC",
        method: "DELETE",
        path: "/api/v1/admin/users",
        title: "批量删除用户",
        status: "Enterprise Base",
        description: "批量删除用户并清理角色关系，需 ADMIN JWT。",
        request: { ids: [1, 2] },
        response: { code: "SUCCESS", message: "success", data: { deleted: true, ids: [1, 2] } }
    },
    {
        group: "RBAC",
        method: "GET",
        path: "/api/v1/admin/roles?page=1&pageSize=10&keyword=&status=",
        title: "角色列表",
        status: "Enterprise Base",
        description: "分页读取角色列表，支持 keyword/status 筛选，需 ADMIN JWT。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: []
        }
    },
    {
        group: "RBAC",
        method: "GET",
        path: "/api/v1/admin/roles/{id}",
        title: "角色详情",
        status: "Enterprise Base",
        description: "读取角色详情，需 ADMIN JWT。",
        pathParams: { id: "1" },
        request: {},
        response: { code: "SUCCESS", message: "success", data: { id: 1 } }
    },
    {
        group: "RBAC",
        method: "POST",
        path: "/api/v1/admin/roles",
        title: "新增角色",
        status: "Enterprise Base",
        description: "新增角色，需 ADMIN JWT。",
        request: {
            roleCode: "OPS",
            roleName: "运营角色",
            descriptionText: "负责模板、题库、Prompt 维护。",
            status: "ACTIVE"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                id: 1
            }
        }
    },
    {
        group: "RBAC",
        method: "POST",
        path: "/api/v1/admin/roles/{id}/permissions",
        title: "角色绑定权限",
        status: "Enterprise Base",
        description: "为角色绑定权限点，需 ADMIN JWT。",
        pathParams: { id: "1" },
        request: {
            permissionCodes: ["admin:question:manage", "admin:template:manage"]
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                updated: true,
                id: 1
            }
        }
    },
    {
        group: "RBAC",
        method: "GET",
        path: "/api/v1/admin/permissions?page=1&pageSize=10&keyword=&status=",
        title: "权限列表",
        status: "Enterprise Base",
        description: "分页读取权限点列表，支持 keyword/status 筛选，需 ADMIN JWT。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: []
        }
    },
    {
        group: "RBAC",
        method: "GET",
        path: "/api/v1/admin/permissions/{id}",
        title: "权限详情",
        status: "Enterprise Base",
        description: "读取权限详情，需 ADMIN JWT。",
        pathParams: { id: "1" },
        request: {},
        response: { code: "SUCCESS", message: "success", data: { id: 1 } }
    },
    {
        group: "RBAC",
        method: "POST",
        path: "/api/v1/admin/permissions",
        title: "新增权限",
        status: "Enterprise Base",
        description: "新增权限点，需 ADMIN JWT。",
        request: {
            permissionCode: "admin:knowledge:manage",
            permissionName: "知识库管理",
            moduleCode: "KNOWLEDGE",
            descriptionText: "允许导入和检索知识库。",
            status: "ACTIVE"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                id: 1
            }
        }
    },
    {
        group: "Interview Session",
        method: "POST",
        path: "/api/v1/interview-sessions",
        title: "创建面试会话",
        status: "Phase 1",
        description: "创建一次候选人模拟面试，并固化本次面试的模型、语音、追问风格和语言配置。",
        request: {
            candidateId: "candidate-001",
            templateId: "template-java-backend-mid",
            config: {
                llmProviderCode: "openai",
                modelName: "gpt-4.1-mini",
                voiceCode: "zh-CN-female-001",
                asrMode: "REALTIME",
                followUpStyle: "BALANCED",
                speechRate: 1.0,
                locale: "zh-CN"
            }
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                sessionId: "session-20260421-000001",
                candidateId: "candidate-001",
                templateId: "template-java-backend-mid",
                status: "CREATED",
                createdAt: "2026-04-21T10:30:00Z"
            }
        }
    },
    {
        group: "Interview Session",
        method: "POST",
        path: "/api/v1/interview-sessions/{sessionId}/start",
        title: "开始面试",
        status: "Phase 1",
        description: "将 CREATED 或 PAUSED 会话推进到 IN_PROGRESS，后续才允许写入候选人回答和 AI 追问。",
        pathParams: { sessionId: "session-20260421-000001" },
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                sessionId: "session-20260421-000001",
                status: "IN_PROGRESS",
                startedAt: "2026-04-21T10:31:00Z"
            }
        }
    },
    {
        group: "Interview Session",
        method: "POST",
        path: "/api/v1/interview-sessions/{sessionId}/pause",
        title: "暂停面试",
        status: "Phase 1",
        description: "暂停进行中的面试。暂停态不推进普通问答，但可以继续恢复。",
        pathParams: { sessionId: "session-20260421-000001" },
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                sessionId: "session-20260421-000001",
                status: "PAUSED",
                pausedAt: "2026-04-21T10:35:00Z"
            }
        }
    },
    {
        group: "Interview Session",
        method: "POST",
        path: "/api/v1/interview-sessions/{sessionId}/resume",
        title: "恢复面试",
        status: "Phase 1",
        description: "将 PAUSED 会话恢复为 IN_PROGRESS，继续允许写入问答消息。",
        pathParams: { sessionId: "session-20260421-000001" },
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                sessionId: "session-20260421-000001",
                status: "IN_PROGRESS",
                resumedAt: "2026-04-21T10:36:00Z"
            }
        }
    },
    {
        group: "Interview Session",
        method: "POST",
        path: "/api/v1/interview-sessions/{sessionId}/messages",
        title: "发送候选人回答",
        status: "Phase 1",
        description: "写入候选人的文本回答。语音 ASR 最终也会转换成这个消息写入接口。",
        pathParams: { sessionId: "session-20260421-000001" },
        request: {
            speaker: "CANDIDATE",
            content: "我通常会先通过慢查询日志定位 SQL，再结合 EXPLAIN 分析索引命中情况。",
            clientMessageId: "client-msg-001"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                messageId: "msg-20260421-000001",
                sessionId: "session-20260421-000001",
                sequenceNo: 1,
                speaker: "CANDIDATE",
                content: "我通常会先通过慢查询日志定位 SQL，再结合 EXPLAIN 分析索引命中情况。",
                createdAt: "2026-04-21T10:37:00Z"
            }
        }
    },
    {
        group: "Interview Session",
        method: "POST",
        path: "/api/v1/interview-sessions/{sessionId}/ai-follow-up",
        title: "触发 AI 追问",
        status: "Phase 1",
        description: "基于最近消息和模板上下文触发真实 AI 追问；当前使用 Spring AI + OpenAI 调用链路。",
        pathParams: { sessionId: "session-20260421-000001" },
        request: {
            lastCandidateMessageId: "msg-20260421-000001",
            followUpStyle: "BALANCED"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                messageId: "msg-20260421-000002",
                sessionId: "session-20260421-000001",
                sequenceNo: 2,
                speaker: "AI_INTERVIEWER",
                content: "如果这个 SQL 已经命中了索引，但查询仍然很慢，你下一步会怎么排查？",
                providerTraceId: "trace-openai-001",
                latencyMs: 820,
                createdAt: "2026-04-21T10:37:05Z"
            }
        }
    },
    {
        group: "Interview Session",
        method: "POST",
        path: "/api/v1/interview-sessions/{sessionId}/end",
        title: "结束面试",
        status: "Phase 1",
        description: "将面试会话切换为 ENDED。结束后进入归档态，不允许继续追加普通问答消息。",
        pathParams: { sessionId: "session-20260421-000001" },
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                sessionId: "session-20260421-000001",
                status: "ENDED",
                endedAt: "2026-04-21T10:50:00Z"
            }
        }
    },
    {
        group: "History & Report",
        method: "GET",
        path: "/api/v1/interview-sessions/{sessionId}",
        title: "查询面试详情",
        status: "Phase 1",
        description: "查询单次面试的基础信息和完整消息列表，支撑历史详情页与面试回放。",
        pathParams: { sessionId: "session-20260421-000001" },
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                sessionId: "session-20260421-000001",
                candidateId: "candidate-001",
                templateId: "template-java-backend-mid",
                status: "ENDED",
                messages: [
                    {
                        messageId: "msg-20260421-000001",
                        sequenceNo: 1,
                        speaker: "CANDIDATE",
                        content: "我通常会先通过慢查询日志定位 SQL。",
                        createdAt: "2026-04-21T10:37:00Z"
                    }
                ]
            }
        }
    },
    {
        group: "History & Report",
        method: "GET",
        path: "/api/v1/candidates/{candidateId}/interview-sessions?page=1&pageSize=10",
        title: "查询候选人历史记录",
        status: "Phase 1",
        description: "按候选人维度分页查询面试历史，支撑最近记录入口和完整历史页。",
        pathParams: { candidateId: "candidate-001" },
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                page: 1,
                pageSize: 10,
                total: 1,
                items: [
                    {
                        sessionId: "session-20260421-000001",
                        templateName: "Java 后端中级面试",
                        status: "ENDED",
                        overallScore: 82.5,
                        overallLevel: "GOOD"
                    }
                ]
            }
        }
    },
    {
        group: "History & Report",
        method: "POST",
        path: "/api/v1/interview-sessions/{sessionId}/report",
        title: "生成面试报告",
        status: "Phase 1",
        description: "基于完整面试消息触发真实 AI 评分与总结，生成结构化报告并落库。",
        pathParams: { sessionId: "session-20260421-000001" },
        request: {
            forceRegenerate: false,
            reportFormat: "MARKDOWN"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                reportId: "report-20260421-000001",
                sessionId: "session-20260421-000001",
                overallScore: 82.5,
                overallLevel: "GOOD",
                summary: "候选人具备较好的问题定位意识。",
                markdownReport: "# 面试报告\n\n## 总评\n候选人具备较好的问题定位意识。"
            }
        }
    },
    {
        group: "History & Report",
        method: "GET",
        path: "/api/v1/interview-sessions/{sessionId}/report",
        title: "查询面试报告",
        status: "Phase 1",
        description: "查询已生成的结构化评分和 Markdown 报告。",
        pathParams: { sessionId: "session-20260421-000001" },
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                reportId: "report-20260421-000001",
                sessionId: "session-20260421-000001",
                overallScore: 82.5,
                overallLevel: "GOOD",
                strengths: ["具备基础排查方法", "表达路径清晰"],
                weaknesses: ["缺少真实项目案例", "对锁等待提及不足"]
            }
        }
    },
    {
        group: "Config Catalog",
        method: "GET",
        path: "/api/v1/interview-templates?jobRole=Java后端&seniorityLevel=mid",
        title: "查询模板列表",
        status: "Phase 1",
        description: "查询可用面试模板，后续后台运营端会维护这些模板。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: [
                {
                    templateId: "template-java-backend-mid",
                    templateName: "Java 后端中级面试",
                    jobRole: "Java后端",
                    seniorityLevel: "mid",
                    status: "ACTIVE"
                }
            ]
        }
    },
    {
        group: "Config Catalog",
        method: "GET",
        path: "/api/v1/speech/tts-voices?locale=zh-CN",
        title: "查询 TTS 音色列表",
        status: "Phase 1",
        description: "查询可选 TTS 音色，支撑候选人语音偏好和后续后台音色配置。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: [
                {
                    voiceCode: "zh-CN-female-001",
                    voiceName: "中文女声 1",
                    providerCode: "openai",
                    locale: "zh-CN",
                    gender: "FEMALE",
                    accent: "mainland",
                    enabled: true
                }
            ]
        }
    },
    {
        group: "Config Catalog",
        method: "GET",
        path: "/api/v1/ai/llm-providers",
        title: "查询 LLM Provider 列表",
        status: "Phase 1",
        description: "查询启用的 LLM Provider，为多模型路由和后续运营配置做准备。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: [
                {
                    providerCode: "openai",
                    providerName: "OpenAI",
                    defaultModel: "gpt-4.1-mini",
                    enabled: true,
                    priority: 100
                }
            ]
        }
    },
    {
        group: "Admin Console",
        method: "GET",
        path: "/api/v1/admin/question-banks?page=1&pageSize=10&keyword=&status=",
        title: "后台题库列表",
        status: "Enterprise Base",
        description: "分页读取后台题库列表，支持 keyword/status 筛选，需 ADMIN JWT。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: []
        }
    },
    {
        group: "Admin Console",
        method: "GET",
        path: "/api/v1/admin/question-banks/{id}",
        title: "后台题目详情",
        status: "Enterprise Base",
        description: "读取题库题目详情，需 ADMIN JWT。",
        pathParams: { id: "1" },
        request: {},
        response: { code: "SUCCESS", message: "success", data: { id: 1 } }
    },
    {
        group: "Admin Console",
        method: "POST",
        path: "/api/v1/admin/question-banks",
        title: "后台新增题目",
        status: "Enterprise Base",
        description: "新增题库题目，需 ADMIN JWT。",
        request: {
            questionCode: "java-thread-001",
            jobRole: "Java后端",
            difficulty: "MEDIUM",
            questionType: "SCENARIO",
            content: "请说明线程池参数应该如何设置。",
            referenceAnswer: "结合核心线程数、队列、拒绝策略说明。",
            status: "ACTIVE"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                id: 1
            }
        }
    },
    {
        group: "Admin Console",
        method: "GET",
        path: "/api/v1/admin/interview-templates?page=1&pageSize=10&keyword=&status=",
        title: "后台模板列表",
        status: "Enterprise Base",
        description: "分页读取后台模板列表，支持 keyword/status 筛选，需 ADMIN JWT。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: []
        }
    },
    {
        group: "Admin Console",
        method: "GET",
        path: "/api/v1/admin/interview-templates/{id}",
        title: "后台模板详情",
        status: "Enterprise Base",
        description: "读取模板详情，需 ADMIN JWT。",
        pathParams: { id: "1" },
        request: {},
        response: { code: "SUCCESS", message: "success", data: { id: 1 } }
    },
    {
        group: "Admin Console",
        method: "POST",
        path: "/api/v1/admin/interview-templates",
        title: "后台新增模板",
        status: "Enterprise Base",
        description: "新增面试模板，需 ADMIN JWT。",
        request: {
            templateCode: "java-backend-senior",
            templateName: "Java 后端高级面试",
            jobRole: "Java后端",
            seniorityLevel: "senior",
            promptProfile: "default",
            status: "ACTIVE"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                id: 1
            }
        }
    },
    {
        group: "Admin Console",
        method: "GET",
        path: "/api/v1/admin/prompt-configs?page=1&pageSize=10&keyword=&status=",
        title: "后台 Prompt 列表",
        status: "Enterprise Base",
        description: "分页读取 Prompt 配置列表，支持 keyword/status 筛选，需 ADMIN JWT。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: []
        }
    },
    {
        group: "Admin Console",
        method: "GET",
        path: "/api/v1/admin/prompt-configs/{id}",
        title: "后台 Prompt 详情",
        status: "Enterprise Base",
        description: "读取 Prompt 配置详情，需 ADMIN JWT。",
        pathParams: { id: "1" },
        request: {},
        response: { code: "SUCCESS", message: "success", data: { id: 1 } }
    },
    {
        group: "Admin Console",
        method: "POST",
        path: "/api/v1/admin/prompt-configs",
        title: "后台新增 Prompt",
        status: "Enterprise Base",
        description: "新增 Prompt 配置，需 ADMIN JWT。",
        request: {
            promptCode: "followup-pressure",
            promptName: "压力型追问 Prompt",
            promptType: "FOLLOW_UP",
            content: "请生成更有压力感的追问。",
            status: "ACTIVE"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                id: 1
            }
        }
    },
    {
        group: "Admin Console",
        method: "GET",
        path: "/api/v1/admin/llm-provider-configs?page=1&pageSize=10&keyword=&status=",
        title: "后台 Provider 配置列表",
        status: "Enterprise Base",
        description: "分页读取 Provider 配置列表，支持 keyword/status 筛选，需 ADMIN JWT。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: []
        }
    },
    {
        group: "Admin Console",
        method: "GET",
        path: "/api/v1/admin/llm-provider-configs/{id}",
        title: "后台 Provider 配置详情",
        status: "Enterprise Base",
        description: "读取 Provider 配置详情，需 ADMIN JWT。",
        pathParams: { id: "1" },
        request: {},
        response: { code: "SUCCESS", message: "success", data: { id: 1 } }
    },
    {
        group: "Admin Console",
        method: "POST",
        path: "/api/v1/admin/llm-provider-configs",
        title: "后台新增 Provider 配置",
        status: "Enterprise Base",
        description: "新增 Provider 配置，需 ADMIN JWT。",
        request: {
            providerCode: "deepseek",
            providerName: "DeepSeek",
            defaultModel: "deepseek-chat",
            enabled: 1,
            priority: 200
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                id: 1
            }
        }
    },
    {
        group: "Enterprise",
        method: "GET",
        path: "/api/v1/enterprise/organizations?page=1&pageSize=10&keyword=&status=",
        title: "企业组织列表",
        status: "Enterprise Base",
        description: "分页读取企业组织列表，支持 keyword/status 筛选，需 ADMIN JWT。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: []
        }
    },
    {
        group: "Enterprise",
        method: "GET",
        path: "/api/v1/enterprise/organizations/{id}",
        title: "企业组织详情",
        status: "Enterprise Base",
        description: "读取企业组织详情，需 ADMIN JWT。",
        pathParams: { id: "1" },
        request: {},
        response: { code: "SUCCESS", message: "success", data: { id: 1 } }
    },
    {
        group: "Enterprise",
        method: "POST",
        path: "/api/v1/enterprise/organizations",
        title: "新增企业组织",
        status: "Enterprise Base",
        description: "新增企业组织，需 ADMIN JWT。",
        request: {
            orgCode: "org-beijing",
            orgName: "北京研发中心",
            status: "ACTIVE"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                id: 1
            }
        }
    },
    {
        group: "Audit & Analytics",
        method: "GET",
        path: "/api/v1/audit/logs",
        title: "审计日志列表",
        status: "Enterprise Base",
        description: "读取后台审计日志，需 ADMIN JWT。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: []
        }
    },
    {
        group: "Audit & Analytics",
        method: "GET",
        path: "/api/v1/analytics/dashboard",
        title: "数据分析看板",
        status: "Enterprise Base",
        description: "读取基础数据分析指标，需 ADMIN JWT。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                totalSessions: 10,
                completedSessions: 8,
                completionRate: 0.8,
                totalReports: 8,
                averageScore: 84.2
            }
        }
    },
    {
        group: "Knowledge RAG",
        method: "GET",
        path: "/api/v1/admin/knowledge/documents",
        title: "知识文档列表",
        status: "Enterprise Base",
        description: "读取知识文档元数据列表，向量索引存放在 Elasticsearch，业务元数据存放在 MySQL。",
        request: {},
        response: {
            code: "SUCCESS",
            message: "success",
            data: []
        }
    },
    {
        group: "Knowledge RAG",
        method: "POST",
        path: "/api/v1/admin/knowledge/documents",
        title: "导入知识文档",
        status: "Enterprise Base",
        description: "将业务文档切片后写入 MySQL 元数据，并将向量索引写入 Elasticsearch。",
        request: {
            documentCode: "resume-001",
            documentType: "RESUME",
            title: "候选人简历 001",
            sourceUri: "minio://resume/resume-001.pdf",
            content: "候选人有 5 年 Java 后端开发经验，熟悉 Spring Boot、MySQL、Redis 和消息队列。"
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: {
                id: 1,
                documentCode: "resume-001"
            }
        }
    },
    {
        group: "Knowledge RAG",
        method: "POST",
        path: "/api/v1/admin/knowledge/search",
        title: "知识向量检索",
        status: "Enterprise Base",
        description: "使用 Elasticsearch 向量检索进行语义搜索，为后续 RAG 问答提供上下文。",
        request: {
            query: "候选人是否有 Java 后端高并发经验？",
            topK: 5
        },
        response: {
            code: "SUCCESS",
            message: "success",
            data: []
        }
    },
    {
        group: "User Preference",
        method: "GET",
        path: "/api/v1/users/{userId}/preferences",
        title: "查询用户偏好",
        status: "New",
        description: "查询候选人的默认面试配置，如默认模板、音色、追问风格和语速。",
        pathParams: { userId: "100" },
        request: {},
        response: {
            code: "SUCCESS",
            data: {
                id: 1,
                userId: 100,
                defaultTemplateId: 1,
                defaultVoiceCode: "zh-CN-female-001",
                defaultFollowUpStyle: "BALANCED",
                defaultSpeechRate: 1.0
            }
        }
    },
    {
        group: "User Preference",
        method: "PUT",
        path: "/api/v1/users/{userId}/preferences",
        title: "更新用户偏好",
        status: "New",
        description: "创建或更新候选人的默认面试偏好配置。",
        pathParams: { userId: "100" },
        request: {
            defaultTemplateId: 1,
            defaultVoiceCode: "zh-CN-female-001",
            defaultFollowUpStyle: "STRICT",
            defaultSpeechRate: 1.2
        },
        response: {
            code: "SUCCESS",
            data: {
                id: 1,
                userId: 100,
                defaultFollowUpStyle: "STRICT",
                defaultSpeechRate: 1.2
            }
        }
    },
    {
        group: "Question Tag",
        method: "GET",
        path: "/api/v1/question-tags?page=1&pageSize=20",
        title: "分页查询标签",
        status: "New",
        description: "分页查询题目标签列表，支持按分组筛选。",
        request: {},
        response: {
            code: "SUCCESS",
            data: { page: 1, pageSize: 20, total: 0, items: [] }
        }
    },
    {
        group: "Question Tag",
        method: "GET",
        path: "/api/v1/question-tags/all",
        title: "查询所有标签",
        status: "New",
        description: "查询全部题目标签（不分页），用于下拉选择。",
        request: {},
        response: {
            code: "SUCCESS",
            data: []
        }
    },
    {
        group: "Question Tag",
        method: "POST",
        path: "/api/v1/question-tags",
        title: "创建标签",
        status: "New",
        description: "创建新的题目标签。",
        request: {
            tagCode: "mysql-index",
            tagName: "MySQL 索引",
            tagGroup: "database"
        },
        response: {
            code: "SUCCESS",
            data: { id: 1, tagCode: "mysql-index", tagName: "MySQL 索引", tagGroup: "database" }
        }
    },
    {
        group: "Notification",
        method: "POST",
        path: "/api/v1/notifications/email",
        title: "发送邮件通知",
        status: "New",
        description: "发送邮件通知，支持 HTML 格式。未启用 SMTP 时降级为日志记录。",
        request: {
            userId: 100,
            email: "candidate@example.com",
            subject: "面试报告已生成",
            content: "<h1>您的面试报告已生成</h1>",
            isHtml: true
        },
        response: {
            code: "SUCCESS",
            data: { id: 1, status: "SENT", channel: "EMAIL" }
        }
    },
    {
        group: "Notification",
        method: "GET",
        path: "/api/v1/notifications?userId=100&page=1&pageSize=10",
        title: "查询用户通知列表",
        status: "New",
        description: "分页查询用户的通知记录。",
        request: {},
        response: {
            code: "SUCCESS",
            data: { page: 1, pageSize: 10, total: 0, items: [] }
        }
    },
    {
        group: "Notification",
        method: "PATCH",
        path: "/api/v1/notifications/{id}/read",
        title: "标记通知已读",
        status: "New",
        description: "将指定通知标记为已读。",
        pathParams: { id: "1" },
        request: {},
        response: {
            code: "SUCCESS",
            data: { read: true, id: 1 }
        }
    },
    {
        group: "Analytics",
        method: "GET",
        path: "/api/v1/analytics/by-template",
        title: "按模板统计",
        status: "New",
        description: "按面试模板统计面试次数和平均分。",
        request: {},
        response: {
            code: "SUCCESS",
            data: [{ templateCode: "java-mid", templateName: "Java 中级", sessionCount: 5, averageScore: 82.0 }]
        }
    },
    {
        group: "Analytics",
        method: "GET",
        path: "/api/v1/analytics/by-job-role",
        title: "按岗位统计",
        status: "New",
        description: "按岗位方向统计面试次数和平均分。",
        request: {},
        response: {
            code: "SUCCESS",
            data: [{ jobRole: "Java后端", sessionCount: 10, averageScore: 78.5 }]
        }
    },
    {
        group: "Analytics",
        method: "GET",
        path: "/api/v1/analytics/daily-trend",
        title: "每日面试趋势",
        status: "New",
        description: "最近 7 天每日面试创建和完成趋势。",
        request: {},
        response: {
            code: "SUCCESS",
            data: [{ date: "2026-05-01", sessionCount: 3, completedCount: 2 }]
        }
    },
    {
        group: "Analytics",
        method: "GET",
        path: "/api/v1/analytics/score-dimensions",
        title: "能力维度分布",
        status: "New",
        description: "各能力维度的平均分、最低分和最高分分布。",
        request: {},
        response: {
            code: "SUCCESS",
            data: [{ dimensionCode: "database", dimensionName: "数据库能力", averageScore: 80.5 }]
        }
    },
    {
        group: "Analytics",
        method: "GET",
        path: "/api/v1/analytics/level-distribution",
        title: "能力等级分布",
        status: "New",
        description: "各能力等级（WEAK/PASS/GOOD/EXCELLENT）的人数和平均分。",
        request: {},
        response: {
            code: "SUCCESS",
            data: [{ overallLevel: "GOOD", count: 20, averageScore: 82.0 }]
        }
    },
    {
        group: "Analytics",
        method: "GET",
        path: "/api/v1/analytics/top-candidates",
        title: "Top 10 活跃候选人",
        status: "New",
        description: "按面试次数排名的 Top 10 活跃候选人。",
        request: {},
        response: {
            code: "SUCCESS",
            data: [{ candidateId: "candidate-001", sessionCount: 5, averageScore: 85.0 }]
        }
    },
    {
        group: "Analytics",
        method: "GET",
        path: "/api/v1/analytics/question-hits",
        title: "题目命中率统计",
        status: "New",
        description: "按难度统计题目命中次数。",
        request: {},
        response: {
            code: "SUCCESS",
            data: [{ difficulty: "MEDIUM", questionCount: 30, hitCount: 120 }]
        }
    },
    {
        group: "Recording",
        method: "GET",
        path: "/api/v1/interview-sessions/{sessionId}/recordings",
        title: "查询会话录制列表",
        status: "New",
        description: "查询指定面试会话的所有录制文件，存储在 MinIO 对象存储。",
        pathParams: { sessionId: "session-001" },
        request: {},
        response: {
            code: "SUCCESS",
            data: []
        }
    },
    {
        group: "Recording",
        method: "DELETE",
        path: "/api/v1/interview-sessions/{sessionId}/recordings/{id}",
        title: "删除面试录制",
        status: "New",
        description: "删除指定录制文件，同步清理 MinIO 中的实际文件。",
        pathParams: { sessionId: "session-001", id: "1" },
        request: {},
        response: {
            code: "SUCCESS",
            data: { deleted: true, id: 1 }
        }
    },
    {
        group: "Interview Stream",
        method: "POST",
        path: "/api/v1/interview-sessions/{sessionId}/messages/stream",
        title: "流式面试对话",
        status: "New",
        description: "发送候选人消息并以 SSE 流式接收 AI 追问回复。事件类型：thinking/answer/done/error。",
        pathParams: { sessionId: "session-001" },
        request: {
            content: "我通常会先通过慢查询日志定位 SQL。"
        },
        response: {
            event: "answer",
            data: { eventType: "answer", content: "如果这个 SQL 已经命中索引但仍然很慢...", done: false }
        }
    }
];

const state = {
    activeIndex: 0,
    filter: ""
};

const endpointList = document.querySelector("#endpointList");
const endpointDetail = document.querySelector("#endpointDetail");
const endpointTemplate = document.querySelector("#endpointTemplate");
const searchInput = document.querySelector("#searchInput");
const baseUrlInput = document.querySelector("#baseUrl");
const resetBaseUrl = document.querySelector("#resetBaseUrl");

function prettyJson(value) {
    return JSON.stringify(value, null, 2);
}

function concretePath(endpoint) {
    let path = endpoint.path;
    Object.entries(endpoint.pathParams || {}).forEach(([key, value]) => {
        path = path.replace(`{${key}}`, value);
    });
    return path;
}

function requestUrl(endpoint) {
    return `${baseUrlInput.value.replace(/\/$/, "")}${concretePath(endpoint)}`;
}

function commandBody(endpoint) {
    const body = prettyJson(endpoint.request);
    return body === "{}" ? "" : body;
}

function curlCommand(endpoint) {
    const body = commandBody(endpoint);
    const lines = [`curl -X ${endpoint.method} "${requestUrl(endpoint)}"`];
    if (body) {
        lines.push(`  -H "Content-Type: application/json"`);
        lines.push(`  -d '${body.replaceAll("'", "'\\''")}'`);
    }
    return lines.join(" \\\n");
}

function powershellCommand(endpoint) {
    const body = commandBody(endpoint);
    const lines = [
        "Invoke-RestMethod `",
        `  -Method ${endpoint.method} \``,
        `  -Uri "${requestUrl(endpoint)}"`
    ];
    if (body) {
        lines[lines.length - 1] += " `";
        lines.push('  -ContentType "application/json" `');
        lines.push(`  -Body '${body}'`);
    }
    return lines.join("\n");
}

async function copyText(text) {
    await navigator.clipboard.writeText(text);
}

function filteredEndpoints() {
    const keyword = state.filter.trim().toLowerCase();
    if (!keyword) {
        return endpoints.map((endpoint, index) => ({ endpoint, index }));
    }
    return endpoints
        .map((endpoint, index) => ({ endpoint, index }))
        .filter(({ endpoint }) => {
            return [
                endpoint.group,
                endpoint.method,
                endpoint.path,
                endpoint.title,
                endpoint.description
            ].join(" ").toLowerCase().includes(keyword);
        });
}

function renderList() {
    endpointList.innerHTML = "";
    let lastGroup = "";
    filteredEndpoints().forEach(({ endpoint, index }) => {
        if (endpoint.group !== lastGroup) {
            const group = document.createElement("div");
            group.className = "group-label";
            group.textContent = endpoint.group;
            endpointList.appendChild(group);
            lastGroup = endpoint.group;
        }

        const button = document.createElement("button");
        button.className = `endpoint-item ${index === state.activeIndex ? "active" : ""}`;
        button.type = "button";
        button.innerHTML = `
            <span class="method ${endpoint.method}">${endpoint.method}</span>
            <span>
                <span class="item-title">${endpoint.title}</span>
                <span class="item-path">${endpoint.path}</span>
            </span>
        `;
        button.addEventListener("click", () => {
            state.activeIndex = index;
            render();
        });
        endpointList.appendChild(button);
    });
}

function renderDetail() {
    const endpoint = endpoints[state.activeIndex] || endpoints[0];
    const node = endpointTemplate.content.cloneNode(true);
    const requestBody = prettyJson(endpoint.request);
    const responseBody = prettyJson(endpoint.response);

    node.querySelector(".method").className = `method ${endpoint.method}`;
    node.querySelector(".method").textContent = endpoint.method;
    node.querySelector(".path").textContent = endpoint.path;
    node.querySelector(".title").textContent = endpoint.title;
    node.querySelector(".description").textContent = endpoint.description;
    node.querySelector(".status-pill").textContent = endpoint.status;
    node.querySelector(".request-body").textContent = requestBody;
    node.querySelector(".response-body").textContent = responseBody;
    node.querySelector(".try-body").value = requestBody;

    node.querySelector(".copy-request").addEventListener("click", () => copyText(requestBody));
    node.querySelector(".copy-response").addEventListener("click", () => copyText(responseBody));
    node.querySelector(".copy-curl").addEventListener("click", () => copyText(curlCommand(endpoint)));
    node.querySelector(".copy-powershell").addEventListener("click", () => copyText(powershellCommand(endpoint)));
    node.querySelector(".send-request").addEventListener("click", async (event) => {
        const article = event.target.closest(".endpoint-detail");
        const result = article.querySelector(".result code");
        const rawBody = article.querySelector(".try-body").value.trim();
        result.textContent = "请求中...";

        try {
            const options = { method: endpoint.method, headers: {} };
            if (endpoint.method !== "GET" && rawBody && rawBody !== "{}") {
                options.headers["Content-Type"] = "application/json";
                options.body = rawBody;
            }
            const response = await fetch(requestUrl(endpoint), options);
            const text = await response.text();
            result.textContent = text || `HTTP ${response.status}`;
        } catch (error) {
            result.textContent = `请求失败：${error.message}`;
        }
    });

    endpointDetail.innerHTML = "";
    endpointDetail.appendChild(node);
}

function render() {
    renderList();
    renderDetail();
}

searchInput.addEventListener("input", (event) => {
    state.filter = event.target.value;
    const first = filteredEndpoints()[0];
    if (first) {
        state.activeIndex = first.index;
    }
    render();
});

resetBaseUrl.addEventListener("click", () => {
    baseUrlInput.value = "http://localhost:8080";
    renderDetail();
});

render();
