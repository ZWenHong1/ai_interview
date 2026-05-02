package org.example.ai_interview.ai.application;

import java.util.List;

/*
 * 结构化面试报告。
 *
 * CTO 视角：
 * 这是 AI 层与 report 层之间的稳定契约，不直接暴露 Spring AI SDK 对象。
 */
public record StructuredInterviewReport(
        double overallScore,
        String overallLevel,
        String summary,
        List<String> strengths,
        List<String> weaknesses,
        List<StructuredScoreItem> scoreItems,
        String markdownReport
) {
}
