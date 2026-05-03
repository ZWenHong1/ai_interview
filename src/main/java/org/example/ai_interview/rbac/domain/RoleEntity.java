package org.example.ai_interview.rbac.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 角色实体。
 */
@Data
@TableName("sys_roles")
public class RoleEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String roleCode;
    private String roleName;
    private String descriptionText;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
