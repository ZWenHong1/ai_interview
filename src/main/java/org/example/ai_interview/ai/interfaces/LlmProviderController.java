package org.example.ai_interview.ai.interfaces;

import org.example.ai_interview.ai.application.LlmProviderApplicationService;
import org.example.ai_interview.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/*
 * LLM Provider REST 接口。
 *
 * CTO 视角：
 * Provider 配置是 AI 能力域的公开目录，候选人端和运营端都应该通过这里读取可用模型。
 */
@RestController
public class LlmProviderController {

    /*
     * LLM Provider 应用服务。
     *
     * 说明：
     * 接口层不关心 Provider 真实鉴权和调用细节。
     */
    private final LlmProviderApplicationService llmProviderApplicationService;

    /*
     * 构造 Provider 接口。
     *
     * @param llmProviderApplicationService LLM Provider 应用服务
     */
    public LlmProviderController(LlmProviderApplicationService llmProviderApplicationService) {
        /* 保存应用服务依赖。 */
        this.llmProviderApplicationService = llmProviderApplicationService;
    }

    /*
     * 查询 LLM Provider 列表。
     *
     * @return 统一响应
     */
    @GetMapping("/api/v1/ai/llm-providers")
    public ApiResponse<List<Map<String, Object>>> listProviders() {
        /* 委托 AI application 层查询 Provider 目录。 */
        return ApiResponse.success(llmProviderApplicationService.listProviders());
    }
}
