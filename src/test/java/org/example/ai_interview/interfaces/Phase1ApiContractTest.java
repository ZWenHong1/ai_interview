package org.example.ai_interview.interfaces;

import org.example.ai_interview.ai.application.InterviewAiGateway;
import org.example.ai_interview.ai.application.StructuredInterviewReport;
import org.example.ai_interview.ai.application.StructuredScoreItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import reactor.core.publisher.Flux;

/*
 * Phase 1 API 契约测试。
 *
 * CTO 视角：
 * 这些测试不关心底层是否已经接 MySQL/Redis，只保证对外接口契约稳定。
 */
@SpringBootTest
@AutoConfigureMockMvc
class Phase1ApiContractTest {

    /*
     * Spring MVC 测试客户端。
     *
     * 说明：
     * 使用 MockMvc 可以验证路由是否注册、响应结构是否符合 Workbench 契约。
     */
    @Autowired
    private MockMvc mockMvc;

    /*
     * AI 网关 mock。
     *
     * 说明：
     * 契约测试关注接口外形，不直接依赖真实 OpenAI 调用。
     */
    @MockBean
    private InterviewAiGateway interviewAiGateway;

    /*
     * 初始化契约测试中的 AI 输出。
     */
    @BeforeEach
    void setUp() {
        /* 让追问接口返回可识别的 mock 文本，证明接口已经走到 AI 网关。 */
        given(interviewAiGateway.generateFollowUp(any()))
                .willReturn("请继续展开说明你是如何定位慢查询根因的？");

        given(interviewAiGateway.streamFollowUp(any()))
                .willReturn(Flux.just("第一段回复。", "第二段回复。"));

        /* 让报告接口返回结构化报告，证明报告链路已经使用 AI 网关结果。 */
        given(interviewAiGateway.generateReport(any()))
                .willReturn(new StructuredInterviewReport(
                        88.5,
                        "EXCELLENT",
                        "这是一份来自测试桩的真实结构化报告。",
                        List.of("结构清晰", "排查思路完整"),
                        List.of("案例细节还可以更完整"),
                        List.of(
                                new StructuredScoreItem(
                                        "communication",
                                        "表达能力",
                                        86.0,
                                        "回答结构完整。",
                                        "继续补充指标和结果。"
                                ),
                                new StructuredScoreItem(
                                        "problem_solving",
                                        "问题分析能力",
                                        91.0,
                                        "能给出完整排查路径。",
                                        "补充更复杂场景的应对方式。"
                                )
                        ),
                        "# 测试报告\n\n这是一份来自 mock 的 Markdown 报告。"
                ));
    }

    /*
     * 模板接口应该返回 Phase 1 模板目录。
     *
     * @throws Exception MockMvc 调用异常
     */
    @Test
    void templates_shouldReturnPhase1Data() throws Exception {
        /* 调用模板查询接口，验证 question interfaces 层已正确接管路由。 */
        mockMvc.perform(get("/api/v1/interview-templates"))
                /* 接口必须返回 200，而不是被静态资源处理成 404。 */
                .andExpect(status().isOk())
                /* 统一响应 code 必须是 SUCCESS。 */
                .andExpect(jsonPath("$.code", is("SUCCESS")))
                /* 模板 ID 必须和 Workbench 示例保持一致。 */
                .andExpect(jsonPath("$.data[0].templateId", is("template-java-backend-mid")));
    }

    /*
     * 创建会话接口应该返回 CREATED 状态。
     *
     * @throws Exception MockMvc 调用异常
     */
    @Test
    void createSession_shouldReturnCreatedSession() throws Exception {
        /* 调用创建会话接口，验证 interview interfaces 层已正确接管路由。 */
        mockMvc.perform(post("/api/v1/interview-sessions")
                        /* 声明请求体为 JSON。 */
                        .contentType(MediaType.APPLICATION_JSON)
                        /* 使用 Workbench 中同款最小创建请求。 */
                        .content("""
                                {
                                  "candidateId": "candidate-001",
                                  "templateId": "template-java-backend-mid"
                                }
                                """))
                /* 接口必须返回 200。 */
                .andExpect(status().isOk())
                /* 统一响应 code 必须是 SUCCESS。 */
                .andExpect(jsonPath("$.code", is("SUCCESS")))
                /* 新建会话必须处于 CREATED 状态。 */
                .andExpect(jsonPath("$.data.status", is("CREATED")));
    }

    /*
     * Provider 接口应该返回 AI 能力域配置目录。
     *
     * @throws Exception MockMvc 调用异常
     */
    @Test
    void providers_shouldReturnPhase1Data() throws Exception {
        /* 调用 Provider 查询接口，验证 ai interfaces 层已正确接管路由。 */
        mockMvc.perform(get("/api/v1/ai/llm-providers"))
                /* 接口必须返回 200。 */
                .andExpect(status().isOk())
                /* 统一响应 code 必须是 SUCCESS。 */
                .andExpect(jsonPath("$.code", is("SUCCESS")))
                /* Provider 编码必须和 Workbench 示例保持一致。 */
                .andExpect(jsonPath("$.data[0].providerCode", is("openai")));
    }

    /*
     * TTS 接口应该返回语音能力域音色目录。
     *
     * @throws Exception MockMvc 调用异常
     */
    @Test
    void voices_shouldReturnPhase1Data() throws Exception {
        /* 调用音色查询接口，验证 speech interfaces 层已正确接管路由。 */
        mockMvc.perform(get("/api/v1/speech/tts-voices"))
                /* 接口必须返回 200。 */
                .andExpect(status().isOk())
                /* 统一响应 code 必须是 SUCCESS。 */
                .andExpect(jsonPath("$.code", is("SUCCESS")))
                /* 音色编码必须和 Workbench 示例保持一致。 */
                .andExpect(jsonPath("$.data[0].voiceCode", is("zh-CN-female-001")));
    }

    /*
     * 报告接口应该返回报告域数据。
     *
     * @throws Exception MockMvc 调用异常
     */
    @Test
    void report_shouldReturnPhase1Data() throws Exception {
        /* 调用报告查询接口，验证 report interfaces 层已正确接管路由。 */
        mockMvc.perform(post("/api/v1/interview-sessions/session-20260421-000001/report"))
                /* 接口必须返回 200。 */
                .andExpect(status().isOk())
                /* 统一响应 code 必须是 SUCCESS。 */
                .andExpect(jsonPath("$.code", is("SUCCESS")))
                /* 报告等级必须来自 AI 网关返回，而不是规则假逻辑。 */
                .andExpect(jsonPath("$.data.overallLevel", is("EXCELLENT")))
                /* 报告总结必须来自 AI 网关返回。 */
                .andExpect(jsonPath("$.data.summary", is("这是一份来自测试桩的真实结构化报告。")));
    }

    /*
     * AI 追问接口应该返回 AI 网关内容。
     *
     * @throws Exception MockMvc 调用异常
     */
    @Test
    void aiFollowUp_shouldReturnGatewayGeneratedText() throws Exception {
        /* 调用 AI 追问接口，验证不再返回固定写死文本。 */
        mockMvc.perform(post("/api/v1/interview-sessions/session-20260421-000001/ai-follow-up"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is("SUCCESS")))
                .andExpect(jsonPath("$.data.content", is("请继续展开说明你是如何定位慢查询根因的？")));
    }

    /*
     * 流式面试接口应该输出 thinking / answer / done 事件。
     *
     * @throws Exception MockMvc 调用异常
     */
    @Test
    void streamInterview_shouldReturnSseEvents() throws Exception {
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/interview-sessions/session-20260421-000001/messages/stream")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "content": "我会先定位慢查询日志，再看执行计划。"
                                }
                                """))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("event:thinking")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("event:answer")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("event:done")));
    }
}
