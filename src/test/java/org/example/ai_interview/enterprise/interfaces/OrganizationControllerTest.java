package org.example.ai_interview.enterprise.interfaces;

import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.enterprise.application.OrganizationApplicationService;
import org.example.ai_interview.enterprise.domain.OrganizationEntity;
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
class OrganizationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrganizationApplicationService organizationApplicationService;

    @Test
    void listOrganizations_shouldReturnPage() throws Exception {
        PageResponse<OrganizationEntity> page = new PageResponse<>();
        page.setPage(1);
        page.setPageSize(10);
        page.setTotal(0);
        page.setItems(java.util.List.of());
        given(organizationApplicationService.listOrganizations(any(AdminPageQuery.class))).willReturn(page);

        mockMvc.perform(get("/api/v1/enterprise/organizations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }

    @Test
    void createOrganization_shouldReturnCreated() throws Exception {
        OrganizationEntity entity = new OrganizationEntity();
        entity.setId(1L);
        entity.setOrgCode("org-001");
        entity.setOrgName("测试组织");
        given(organizationApplicationService.createOrganization(any())).willReturn(entity);

        mockMvc.perform(post("/api/v1/enterprise/organizations")
                        .contentType("application/json")
                        .content("{\"orgCode\":\"org-001\",\"orgName\":\"测试组织\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
