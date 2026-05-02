package org.example.ai_interview.report.interfaces.dto;

import java.util.List;

/*
 * 面试报告响应 DTO。
 */
public class InterviewReportResponse {

    private String reportId;
    private String sessionId;
    private Object overallScore;
    private Object overallLevel;
    private String summary;
    private List<String> strengths;
    private List<String> weaknesses;
    private List<InterviewScoreItemResponse> scoreItems;
    private String markdownReport;
    private String generatedAt;

    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public Object getOverallScore() { return overallScore; }
    public void setOverallScore(Object overallScore) { this.overallScore = overallScore; }
    public Object getOverallLevel() { return overallLevel; }
    public void setOverallLevel(Object overallLevel) { this.overallLevel = overallLevel; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<String> getStrengths() { return strengths; }
    public void setStrengths(List<String> strengths) { this.strengths = strengths; }
    public List<String> getWeaknesses() { return weaknesses; }
    public void setWeaknesses(List<String> weaknesses) { this.weaknesses = weaknesses; }
    public List<InterviewScoreItemResponse> getScoreItems() { return scoreItems; }
    public void setScoreItems(List<InterviewScoreItemResponse> scoreItems) { this.scoreItems = scoreItems; }
    public String getMarkdownReport() { return markdownReport; }
    public void setMarkdownReport(String markdownReport) { this.markdownReport = markdownReport; }
    public String getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(String generatedAt) { this.generatedAt = generatedAt; }
}
