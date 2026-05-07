package org.example.ai_interview.rbac.interfaces;

import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.rbac.application.PermissionApplicationService;
import org.example.ai_interview.rbac.domain.PermissionEntity;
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
class PermissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PermissionApplicationService permissionApplicationService;

    @Test
    void listPermissions_shouldReturnPage() throws Exception {
        PageResponse<PermissionEntity> page = new PageResponse<>();
        page.setPage(1);
        page.setPageSize(10);
        page.setTotal(0);
        page.setItems(java.util.List.of());
        given(permissionApplicationService.listPermissions(any(AdminPageQuery.class))).willReturn(page);

        mockMvc.perform(get("/api/v1/admin/permissions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }

    @Test
    void createPermission_shouldReturnCreated() throws Exception {
        PermissionEntity entity = new PermissionEntity();
        entity.setId(1L);
        entity.setPermissionCode("interview:create");
        given(permissionApplicationService.createPermission(any())).willReturn(entity);

        mockMvc.perform(post("/api/v1/admin/permissions")
                        .contentType("application/json")
                        .content("{\"permissionCode\":\"interview:create\",\"permissionName\":\"创建面试\",\"moduleCode\":\"interview\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
