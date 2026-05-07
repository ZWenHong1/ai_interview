package org.example.ai_interview.user.interfaces;

import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.user.application.UserAdminApplicationService;
import org.example.ai_interview.auth.domain.UserEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class UserAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserAdminApplicationService userAdminApplicationService;

    @Test
    void listUsers_shouldReturnPage() throws Exception {
        PageResponse<UserEntity> page = new PageResponse<>();
        page.setPage(1);
        page.setPageSize(10);
        page.setTotal(0);
        page.setItems(java.util.List.of());
        given(userAdminApplicationService.listUsers(any())).willReturn(page);

        mockMvc.perform(get("/api/v1/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }

    @Test
    void createUser_shouldReturnCreated() throws Exception {
        UserEntity entity = new UserEntity();
        entity.setId(1L);
        entity.setUsername("admin001");
        given(userAdminApplicationService.createUser(any())).willReturn(entity);

        mockMvc.perform(post("/api/v1/admin/users")
                        .contentType("application/json")
                        .content("{\"username\":\"admin001\",\"password\":\"123456\",\"displayName\":\"管理员\",\"roleCodes\":[\"ADMIN\"],\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
