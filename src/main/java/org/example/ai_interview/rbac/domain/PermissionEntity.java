package org.example.ai_interview.rbac.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 权限实体。
 */
@Data
@TableName("sys_permissions")
public class PermissionEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String permissionCode;
    private String permissionName;
    private String moduleCode;
    private String descriptionText;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
