package org.example.ai_interview.common.util;

import org.example.ai_interview.history.interfaces.dto.CandidateHistoryResponse;
import org.example.ai_interview.history.interfaces.dto.InterviewHistoryItemResponse;
import org.example.ai_interview.interview.interfaces.dto.InterviewMessageResponse;
import org.example.ai_interview.interview.interfaces.dto.InterviewSessionDetailResponse;
import org.example.ai_interview.interview.interfaces.dto.InterviewSessionResponse;
import org.example.ai_interview.report.interfaces.dto.InterviewReportResponse;
import org.example.ai_interview.report.interfaces.dto.InterviewScoreItemResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/*
 * 候选人主链路视图对象转换器。
 *
 * CTO 视角：
 * 主链路 DTO 化之后，Controller 和 Service 的职责会更清晰，接口契约也更稳定。
 */
public final class InterviewViewMapper {

    private InterviewViewMapper() {
    }

    public static InterviewSessionResponse toSessionResponse(Map<String, Object> data) {
        InterviewSessionResponse response = new InterviewSessionResponse();
        response.setSessionId(stringValue(data.get("sessionId")));
        response.setCandidateId(stringValue(data.get("candidateId")));
        response.setTemplateId(stringValue(data.get("templateId")));
        response.setStatus(stringValue(data.get("status")));
        response.setCreatedAt(stringValue(data.get("createdAt")));
        response.setStartedAt(stringValue(data.get("startedAt")));
        response.setPausedAt(stringValue(data.get("pausedAt")));
        response.setResumedAt(stringValue(data.get("resumedAt")));
        response.setEndedAt(stringValue(data.get("endedAt")));
        return response;
    }

    public static InterviewMessageResponse toMessageResponse(Map<String, Object> data) {
        InterviewMessageResponse response = new InterviewMessageResponse();
        response.setMessageId(stringValue(data.get("messageId")));
        response.setSessionId(stringValue(data.get("sessionId")));
        response.setSequenceNo(integerValue(data.get("sequenceNo")));
        response.setSpeaker(stringValue(data.get("speaker")));
        response.setContent(stringValue(data.get("content")));
        response.setProviderTraceId(stringValue(data.get("providerTraceId")));
        response.setLatencyMs(integerValue(data.get("latencyMs")));
        response.setCreatedAt(stringValue(data.get("createdAt")));
        return response;
    }

    @SuppressWarnings("unchecked")
    public static InterviewSessionDetailResponse toSessionDetailResponse(Map<String, Object> data) {
        InterviewSessionDetailResponse response = new InterviewSessionDetailResponse();
        response.setSessionId(stringValue(data.get("sessionId")));
        response.setCandidateId(stringValue(data.get("candidateId")));
        response.setTemplateId(stringValue(data.get("templateId")));
        response.setTemplateName(stringValue(data.get("templateName")));
        response.setJobRole(stringValue(data.get("jobRole")));
        response.setSeniorityLevel(stringValue(data.get("seniorityLevel")));
        response.setStatus(stringValue(data.get("status")));
        response.setCreatedAt(stringValue(data.get("createdAt")));
        response.setStartedAt(stringValue(data.get("startedAt")));
        response.setEndedAt(stringValue(data.get("endedAt")));

        List<InterviewMessageResponse> messages = new ArrayList<>();
        Object rawMessages = data.get("messages");
        if (rawMessages instanceof List<?> messageList) {
            for (Object item : messageList) {
                if (item instanceof Map<?, ?> messageMap) {
                    messages.add(toMessageResponse((Map<String, Object>) messageMap));
                }
            }
        }
        response.setMessages(messages);
        return response;
    }

    @SuppressWarnings("unchecked")
    public static CandidateHistoryResponse toCandidateHistoryResponse(Map<String, Object> data) {
        CandidateHistoryResponse response = new CandidateHistoryResponse();
        response.setPage(longValue(data.get("page")));
        response.setPageSize(longValue(data.get("pageSize")));
        response.setTotal(longValue(data.get("total")));

        List<InterviewHistoryItemResponse> items = new ArrayList<>();
        Object rawItems = data.get("items");
        if (rawItems instanceof List<?> itemList) {
            for (Object item : itemList) {
                if (item instanceof Map<?, ?> rowMap) {
                    Map<String, Object> row = (Map<String, Object>) rowMap;
                    InterviewHistoryItemResponse historyItem = new InterviewHistoryItemResponse();
                    historyItem.setSessionId(stringValue(row.get("sessionId")));
                    historyItem.setCandidateId(stringValue(row.get("candidateId")));
                    historyItem.setTemplateId(stringValue(row.get("templateId")));
                    historyItem.setTemplateName(stringValue(row.get("templateName")));
                    historyItem.setStatus(stringValue(row.get("status")));
                    historyItem.setOverallScore(row.get("overallScore"));
                    historyItem.setOverallLevel(row.get("overallLevel"));
                    historyItem.setCreatedAt(row.get("createdAt"));
                    historyItem.setEndedAt(row.get("endedAt"));
                    items.add(historyItem);
                }
            }
        }
        response.setItems(items);
        return response;
    }

    @SuppressWarnings("unchecked")
    public static InterviewReportResponse toReportResponse(Map<String, Object> data) {
        InterviewReportResponse response = new InterviewReportResponse();
        response.setReportId(stringValue(data.get("reportId")));
        response.setSessionId(stringValue(data.get("sessionId")));
        response.setOverallScore(data.get("overallScore"));
        response.setOverallLevel(data.get("overallLevel"));
        response.setSummary(stringValue(data.get("summary")));
        response.setStrengths((List<String>) data.get("strengths"));
        response.setWeaknesses((List<String>) data.get("weaknesses"));
        response.setMarkdownReport(stringValue(data.get("markdownReport")));
        response.setGeneratedAt(stringValue(data.get("generatedAt")));

        List<InterviewScoreItemResponse> scoreItems = new ArrayList<>();
        Object rawItems = data.get("scoreItems");
        if (rawItems instanceof List<?> itemList) {
            for (Object item : itemList) {
                if (item instanceof Map<?, ?> rowMap) {
                    Map<String, Object> row = (Map<String, Object>) rowMap;
                    InterviewScoreItemResponse scoreItem = new InterviewScoreItemResponse();
                    scoreItem.setDimensionCode(stringValue(row.get("dimensionCode")));
                    scoreItem.setDimensionName(stringValue(row.get("dimensionName")));
                    scoreItem.setScore(row.get("score"));
                    scoreItem.setEvidence(stringValue(row.get("evidence")));
                    scoreItem.setSuggestion(stringValue(row.get("suggestion")));
                    scoreItems.add(scoreItem);
                }
            }
        }
        response.setScoreItems(scoreItems);
        return response;
    }

    private static String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static Integer integerValue(Object value) {
        return value == null ? null : Integer.valueOf(String.valueOf(value));
    }

    private static long longValue(Object value) {
        return value == null ? 0L : Long.parseLong(String.valueOf(value));
    }
}
