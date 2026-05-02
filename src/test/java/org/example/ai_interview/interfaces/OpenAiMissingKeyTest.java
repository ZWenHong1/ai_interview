package org.example.ai_interview.interfaces;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/*
 * OpenAI 缺少 API Key 场景测试。
 *
 * CTO 视角：
 * 真实 AI 未配置时必须返回清晰业务错误，而不是 500 堆栈。
 */
@SpringBootTest(properties = "app.ai.openai.api-key=")
@AutoConfigureMockMvc
class OpenAiMissingKeyTest {

    /*
     * Spring MVC 测试客户端。
     *
     * 说明：
     * 用于验证真实接口在缺少 API Key 时的返回行为。
     */
    @Autowired
    private MockMvc mockMvc;

    /*
     * 缺少 OpenAI Key 时，AI 追问接口应该返回稳定业务错误。
     *
     * @throws Exception MockMvc 调用异常
     */
    @Test
    void aiFollowUp_shouldReturnBusinessErrorWhenOpenAiKeyMissing() throws Exception {
        /* 调用真实 AI 追问接口，验证缺少 key 时不会抛 500。 */
        mockMvc.perform(post("/api/v1/interview-sessions/session-20260421-000001/ai-follow-up"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code", is("LLM_PROVIDER_UNAVAILABLE")))
                .andExpect(jsonPath("$.message", is("缺少 OPENAI_API_KEY，无法调用真实 OpenAI 模型")));
    }
}
