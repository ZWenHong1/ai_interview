package org.example.ai_interview.question.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 题目标签实体。
 *
 * CTO 视角：
 * 标签用于技能画像、题目命中率和薄弱点分析。
 */
@Data
@TableName("question_tags")
public class QuestionTagEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tagCode;
    private String tagName;
    private String tagGroup;
    private LocalDateTime createdAt;
}
