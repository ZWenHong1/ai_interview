package org.example.ai_interview.auth.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
 * 注册请求 DTO。
 */
public class RegisterRequest {

    @NotBlank(message = "username 不能为空")
    @Size(min = 4, max = 32, message = "username 长度必须在 4 到 32 之间")
    private String username;

    @NotBlank(message = "password 不能为空")
    @Size(min = 6, max = 64, message = "password 长度必须在 6 到 64 之间")
    private String password;

    @NotBlank(message = "displayName 不能为空")
    @Size(min = 2, max = 40, message = "displayName 长度必须在 2 到 40 之间")
    private String displayName;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
}
