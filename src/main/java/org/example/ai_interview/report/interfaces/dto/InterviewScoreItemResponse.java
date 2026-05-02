package org.example.ai_interview.report.interfaces.dto;

/*
 * 面试评分项响应 DTO。
 */
public class InterviewScoreItemResponse {

    private String dimensionCode;
    private String dimensionName;
    private Object score;
    private String evidence;
    private String suggestion;

    public String getDimensionCode() { return dimensionCode; }
    public void setDimensionCode(String dimensionCode) { this.dimensionCode = dimensionCode; }
    public String getDimensionName() { return dimensionName; }
    public void setDimensionName(String dimensionName) { this.dimensionName = dimensionName; }
    public Object getScore() { return score; }
    public void setScore(Object score) { this.score = score; }
    public String getEvidence() { return evidence; }
    public void setEvidence(String evidence) { this.evidence = evidence; }
    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
}
