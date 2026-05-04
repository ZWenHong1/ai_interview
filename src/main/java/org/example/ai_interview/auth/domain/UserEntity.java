package org.example.ai_interview.auth.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 用户实体。
 *
 * CTO 视角：
 * 用户体系是企业化后台的基础实体，登录、角色、组织归属都从这里展开。
 */
@Data
@TableName("users")
public class UserEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String externalId;
    private String username;
    private String passwordHash;
    private String displayName;
    private String role;
    private String status;
    private Long organizationId;
    private Long tenantId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
