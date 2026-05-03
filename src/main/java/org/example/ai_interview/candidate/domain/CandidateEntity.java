package org.example.ai_interview.candidate.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 候选人实体。
 *
 * CTO 视角：
 * 候选人是面试系统的外部用户，需要独立管理基本信息、联系方式和面试历史。
 */
@Data
@TableName("users")
public class CandidateEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String externalId;
    private String displayName;
    private String email;
    private String phone;
    private String resumeUrl;
    private String role;
    private String status;
    private Long organizationId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
