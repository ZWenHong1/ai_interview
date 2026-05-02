package org.example.ai_interview.interview.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InterviewSessionTest {

    @Test
    void start_shouldMoveCreatedSessionToInProgress() {
        InterviewSession session = InterviewSession.create("candidate-001", "template-java-backend");

        session.start();

        assertThat(session.status()).isEqualTo(InterviewSessionStatus.IN_PROGRESS);
    }

    @Test
    void pause_shouldOnlyAllowInProgressSession() {
        InterviewSession session = InterviewSession.create("candidate-001", "template-java-backend");

        assertThatThrownBy(session::pause)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("IN_PROGRESS");
    }

    @Test
    void appendMessage_shouldRejectEndedSession() {
        InterviewSession session = InterviewSession.create("candidate-001", "template-java-backend");
        session.start();
        session.end();

        assertThatThrownBy(() -> session.appendMessage(InterviewSpeaker.CANDIDATE, "我会使用索引优化慢查询。"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ended");
    }

    @Test
    void appendMessage_shouldKeepOrderedConversationMessages() {
        InterviewSession session = InterviewSession.create("candidate-001", "template-java-backend");
        session.start();

        session.appendMessage(InterviewSpeaker.AI_INTERVIEWER, "请介绍一次你处理线上故障的经历。");
        session.appendMessage(InterviewSpeaker.CANDIDATE, "我先止血，再复盘根因。");

        assertThat(session.messages())
                .extracting(InterviewMessage::content)
                .containsExactly("请介绍一次你处理线上故障的经历。", "我先止血，再复盘根因。");
    }
}
