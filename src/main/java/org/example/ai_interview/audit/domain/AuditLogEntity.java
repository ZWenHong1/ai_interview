package org.example.ai_interview.audit.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 审计日志实体。
 */
@Data
@TableName("audit_logs")
public class AuditLogEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String operatorUsername;
    private String operatorRole;
    private String actionType;
    private String targetType;
    private String targetId;
    private String detail;
    private LocalDateTime createdAt;
}
