package org.example.ai_interview.enterprise.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 企业组织实体。
 */
@Data
@TableName("organizations")
public class OrganizationEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orgCode;
    private String orgName;
    private Long tenantId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
