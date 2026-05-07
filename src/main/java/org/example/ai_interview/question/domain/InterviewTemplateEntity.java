package org.example.ai_interview.question.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 面试模板实体。
 */
@Data
@TableName("interview_templates")
public class InterviewTemplateEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String templateCode;
    private String templateName;
    private String jobRole;
    private String seniorityLevel;
    private String strategyJson;
    private String promptProfile;
    private Long tenantId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
