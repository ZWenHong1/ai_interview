package org.example.ai_interview.interview.domain;

/*
 * 面试会话状态。
 *
 * CTO 视角：
 * 状态枚举不是展示字段，而是面试业务的“流程闸门”。
 * 所有开始、暂停、恢复、结束、写入消息的规则，都应该围绕这里的状态收敛。
 */
public enum InterviewSessionStatus {

    /*
     * 已创建。
     *
     * 说明：
     * 会话已经被创建，但还没有真正进入面试过程。
     */
    CREATED,

    /*
     * 进行中。
     *
     * 说明：
     * 当前允许候选人回答、AI 追问、流式问答和消息落库。
     */
    IN_PROGRESS,

    /*
     * 已暂停。
     *
     * 说明：
     * 当前不继续推进问答，但会话仍然可以恢复。
     */
    PAUSED,

    /*
     * 已结束。
     *
     * 说明：
     * 当前会话进入归档态，不允许继续追加业务消息。
     */
    ENDED
}
