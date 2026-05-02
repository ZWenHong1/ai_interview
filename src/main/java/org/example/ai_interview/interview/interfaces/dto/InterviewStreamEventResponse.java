package org.example.ai_interview.interview.interfaces.dto;

/*
 * 流式事件响应 DTO。
 *
 * CTO 视角：
 * 用统一事件结构承载 thinking / answer / done / error，前端处理成本最低。
 */
public class InterviewStreamEventResponse {

    private String eventType;
    private String sessionId;
    private String messageId;
    private Integer sequenceNo;
    private String content;
    private Boolean done;

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }
    public Integer getSequenceNo() { return sequenceNo; }
    public void setSequenceNo(Integer sequenceNo) { this.sequenceNo = sequenceNo; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Boolean getDone() { return done; }
    public void setDone(Boolean done) { this.done = done; }
}
