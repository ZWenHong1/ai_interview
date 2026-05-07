package org.example.ai_interview.question.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 题库实体。
 */
@Data
@TableName("question_banks")
public class QuestionBankEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String questionCode;
    private String jobRole;
    private String difficulty;
    private String questionType;
    private String content;
    private String referenceAnswer;
    private String evaluationPoints;
    private Long tenantId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
