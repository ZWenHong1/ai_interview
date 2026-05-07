package org.example.ai_interview.interview.interfaces;

import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.util.InterviewViewMapper;
import org.example.ai_interview.history.interfaces.dto.CandidateHistoryResponse;
import org.example.ai_interview.interview.application.InterviewSessionApplicationService;
import org.example.ai_interview.interview.interfaces.dto.AppendInterviewMessageRequest;
import org.example.ai_interview.interview.interfaces.dto.CreateInterviewSessionRequest;
import org.example.ai_interview.interview.interfaces.dto.InterviewMessageResponse;
import org.example.ai_interview.interview.interfaces.dto.InterviewSessionDetailResponse;
import org.example.ai_interview.interview.interfaces.dto.InterviewSessionResponse;
import org.example.ai_interview.interview.interfaces.dto.InterviewStreamEventResponse;
import org.example.ai_interview.interview.interfaces.dto.InterviewStreamRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import reactor.core.publisher.Flux;

/*
 * 面试会话 REST 接口。
 *
 * CTO 视角：
 * 这里属于 interfaces 层，只做 HTTP 到应用用例的转换，不写数据库、不拼 Prompt、不直接调用模型。
 */
@RestController
public class InterviewSessionController {

    /*
     * 面试会话应用服务。
     *
     * 说明：
     * Controller 通过应用服务推进业务用例，保持接口层足够薄。
     */
    private final InterviewSessionApplicationService interviewSessionApplicationService;

    /*
     * 构造面试会话接口。
     *
     * @param interviewSessionApplicationService 面试会话应用服务
     */
    public InterviewSessionController(InterviewSessionApplicationService interviewSessionApplicationService) {
        /* 保存应用服务依赖，使用构造注入便于测试和后续替换实现。 */
        this.interviewSessionApplicationService = interviewSessionApplicationService;
    }

    /*
     * 创建面试会话。
     *
     * @param request 创建请求
     * @return 统一响应
     */
    @PostMapping("/api/v1/interview-sessions")
    public ApiResponse<InterviewSessionResponse> createSession(@Valid @RequestBody CreateInterviewSessionRequest request) {
        /* 委托 application 层处理创建会话用例。 */
        return ApiResponse.success(InterviewViewMapper.toSessionResponse(interviewSessionApplicationService.createSession(Map.of(
                "candidateId", request.getCandidateId(),
                "templateId", request.getTemplateId()
        ))));
    }

    /*
     * 开始面试。
     *
     * @param sessionId 会话 ID
     * @return 统一响应
     */
    @PostMapping("/api/v1/interview-sessions/{sessionId}/start")
    public ApiResponse<InterviewSessionResponse> startSession(@PathVariable String sessionId) {
        /* 委托 application 层处理状态推进。 */
        return ApiResponse.success(InterviewViewMapper.toSessionResponse(interviewSessionApplicationService.startSession(sessionId)));
    }

    /*
     * 暂停面试。
     *
     * @param sessionId 会话 ID
     * @return 统一响应
     */
    @PostMapping("/api/v1/interview-sessions/{sessionId}/pause")
    public ApiResponse<InterviewSessionResponse> pauseSession(@PathVariable String sessionId) {
        /* 委托 application 层处理暂停动作。 */
        return ApiResponse.success(InterviewViewMapper.toSessionResponse(interviewSessionApplicationService.pauseSession(sessionId)));
    }

    /*
     * 恢复面试。
     *
     * @param sessionId 会话 ID
     * @return 统一响应
     */
    @PostMapping("/api/v1/interview-sessions/{sessionId}/resume")
    public ApiResponse<InterviewSessionResponse> resumeSession(@PathVariable String sessionId) {
        /* 委托 application 层处理恢复动作。 */
        return ApiResponse.success(InterviewViewMapper.toSessionResponse(interviewSessionApplicationService.resumeSession(sessionId)));
    }

    /*
     * 追加面试消息。
     *
     * @param sessionId 会话 ID
     * @param request 消息请求
     * @return 统一响应
     */
    @PostMapping("/api/v1/interview-sessions/{sessionId}/messages")
    public ApiResponse<InterviewMessageResponse> appendMessage(
            @PathVariable String sessionId,
            @Valid @RequestBody AppendInterviewMessageRequest request
    ) {
        /* 委托 application 层处理消息写入。 */
        return ApiResponse.success(InterviewViewMapper.toMessageResponse(interviewSessionApplicationService.appendMessage(sessionId, Map.of(
                "speaker", request.getSpeaker(),
                "content", request.getContent()
        ))));
    }

    /*
     * 触发 AI 追问。
     *
     * @param sessionId 会话 ID
     * @return 统一响应
     */
    @PostMapping("/api/v1/interview-sessions/{sessionId}/ai-follow-up")
    public ApiResponse<InterviewMessageResponse> aiFollowUp(@PathVariable String sessionId) {
        /* 委托 application 层处理追问编排，后续会接 LLM Gateway。 */
        return ApiResponse.success(InterviewViewMapper.toMessageResponse(interviewSessionApplicationService.createAiFollowUp(sessionId)));
    }

    /*
     * 结束面试。
     *
     * @param sessionId 会话 ID
     * @return 统一响应
     */
    @PostMapping("/api/v1/interview-sessions/{sessionId}/end")
    public ApiResponse<InterviewSessionResponse> endSession(@PathVariable String sessionId) {
        /* 委托 application 层处理结束动作。 */
        return ApiResponse.success(InterviewViewMapper.toSessionResponse(interviewSessionApplicationService.endSession(sessionId)));
    }

    /*
     * 查询面试详情。
     *
     * @param sessionId 会话 ID
     * @return 统一响应
     */
    @GetMapping("/api/v1/interview-sessions/{sessionId}")
    public ApiResponse<InterviewSessionDetailResponse> sessionDetail(@PathVariable String sessionId) {
        /* 委托 application 层查询详情聚合数据。 */
        return ApiResponse.success(InterviewViewMapper.toSessionDetailResponse(interviewSessionApplicationService.sessionDetail(sessionId)));
    }

    /*
     * 查询候选人历史记录。
     *
     * @param candidateId 候选人 ID
     * @param page 页码
     * @param pageSize 每页大小
     * @return 统一响应
     */
    @GetMapping("/api/v1/candidates/{candidateId}/interview-sessions")
    public ApiResponse<CandidateHistoryResponse> candidateHistory(
            @PathVariable String candidateId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        /* 委托 application 层查询候选人历史。 */
        return ApiResponse.success(InterviewViewMapper.toCandidateHistoryResponse(interviewSessionApplicationService.candidateHistory(candidateId, page, pageSize)));
    }

    /*
     * 流式发送候选人消息并接收 AI 回复。
     *
     * @param sessionId 会话 ID
     * @param request 流式请求
     * @return SSE 事件流
     */
    @PostMapping(path = "/api/v1/interview-sessions/{sessionId}/messages/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<InterviewStreamEventResponse>> streamMessage(
            @PathVariable String sessionId,
            @Valid @RequestBody InterviewStreamRequest request
    ) {
        /* 委托 application 层处理流式问答用例。 */
        return interviewSessionApplicationService.streamInterviewMessage(sessionId, request.getContent());
    }
}
