package org.example.ai_interview.question.application;

import org.example.ai_interview.question.infrastructure.InterviewTemplateRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/*
 * 面试模板应用服务。
 *
 * CTO 视角：
 * 模板属于题库与模板域，不应该放在面试会话 Controller 里。
 * 后续题库管理、Prompt 组装和岗位策略都会从这里继续演进。
 */
@Service
public class InterviewTemplateApplicationService {

    /*
     * 模板仓储。
     *
     * 说明：
     * 当前从 MySQL 读取模板目录。
     */
    private final InterviewTemplateRepository interviewTemplateRepository;

    /*
     * 构造模板应用服务。
     *
     * @param interviewTemplateRepository 模板仓储
     */
    public InterviewTemplateApplicationService(InterviewTemplateRepository interviewTemplateRepository) {
        /* 保存仓储依赖。 */
        this.interviewTemplateRepository = interviewTemplateRepository;
    }

    /*
     * 查询面试模板列表。
     *
     * @return 模板列表
     */
    public List<Map<String, Object>> listTemplates() {
        /* 直接从 MySQL 读取启用模板目录。 */
        return interviewTemplateRepository.findAllActive();
    }
}
