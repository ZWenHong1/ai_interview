package org.example.ai_interview.interfaces;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/*
 * 后台权限控制测试。
 *
 * CTO 视角：
 * 这里验证后台接口是按权限点控制，而不是只靠角色名放行。
 */
@SpringBootTest
@AutoConfigureMockMvc
class AdminSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN", "admin:question:manage"})
    void adminQuestionBank_shouldAllowWhenPermissionExists() throws Exception {
        mockMvc.perform(get("/api/v1/admin/question-banks"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void adminQuestionBank_shouldDenyWhenPermissionMissing() throws Exception {
        mockMvc.perform(get("/api/v1/admin/question-banks"))
                .andExpect(status().isForbidden());
    }
}
