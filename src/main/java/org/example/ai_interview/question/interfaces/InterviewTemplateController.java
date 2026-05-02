package org.example.ai_interview.question.interfaces;

import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.question.application.InterviewTemplateApplicationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/*
 * 面试模板 REST 接口。
 *
 * CTO 视角：
 * 模板接口属于题库与模板域，为候选人端和后续运营后台提供统一模板目录。
 */
@RestController
public class InterviewTemplateController {

    /*
     * 面试模板应用服务。
     *
     * 说明：
     * 当前提供演示数据，后续接入模板表与题库策略。
     */
    private final InterviewTemplateApplicationService interviewTemplateApplicationService;

    /*
     * 构造模板接口。
     *
     * @param interviewTemplateApplicationService 面试模板应用服务
     */
    public InterviewTemplateController(InterviewTemplateApplicationService interviewTemplateApplicationService) {
        /* 保存模板应用服务依赖。 */
        this.interviewTemplateApplicationService = interviewTemplateApplicationService;
    }

    /*
     * 查询模板列表。
     *
     * @return 统一响应
     */
    @GetMapping("/api/v1/interview-templates")
    public ApiResponse<List<Map<String, Object>>> listTemplates() {
        /* 委托 question application 层查询模板目录。 */
        return ApiResponse.success(interviewTemplateApplicationService.listTemplates());
    }
}
