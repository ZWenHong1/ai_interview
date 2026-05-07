package org.example.ai_interview.rbac.interfaces;

import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.rbac.application.RoleApplicationService;
import org.example.ai_interview.rbac.domain.RoleEntity;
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
class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RoleApplicationService roleApplicationService;

    @Test
    void listRoles_shouldReturnPage() throws Exception {
        PageResponse<RoleEntity> page = new PageResponse<>();
        page.setPage(1);
        page.setPageSize(10);
        page.setTotal(0);
        page.setItems(java.util.List.of());
        given(roleApplicationService.listRoles(any(AdminPageQuery.class))).willReturn(page);

        mockMvc.perform(get("/api/v1/admin/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }

    @Test
    void createRole_shouldReturnCreated() throws Exception {
        RoleEntity entity = new RoleEntity();
        entity.setId(1L);
        entity.setRoleCode("ADMIN");
        entity.setRoleName("管理员");
        given(roleApplicationService.createRole(any())).willReturn(entity);

        mockMvc.perform(post("/api/v1/admin/roles")
                        .contentType("application/json")
                        .content("{\"roleCode\":\"ADMIN\",\"roleName\":\"管理员\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
