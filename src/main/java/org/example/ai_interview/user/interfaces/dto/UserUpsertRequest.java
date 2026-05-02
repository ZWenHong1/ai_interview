package org.example.ai_interview.user.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/*
 * 用户新增或更新请求 DTO。
 */
public class UserUpsertRequest {
    @NotBlank(message = "username 不能为空")
    private String username;
    @NotBlank(message = "displayName 不能为空")
    private String displayName;
    private String password;
    @NotBlank(message = "status 不能为空")
    private String status;
    @NotEmpty(message = "roleCodes 不能为空")
    private List<String> roleCodes;
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<String> getRoleCodes() { return roleCodes; }
    public void setRoleCodes(List<String> roleCodes) { this.roleCodes = roleCodes; }
}
