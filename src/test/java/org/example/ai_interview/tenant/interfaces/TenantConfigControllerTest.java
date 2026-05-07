package org.example.ai_interview.tenant.interfaces;

import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.tenant.application.TenantConfigApplicationService;
import org.example.ai_interview.tenant.domain.TenantConfigEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class TenantConfigControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TenantConfigApplicationService tenantConfigApplicationService;

    @Test
    void listConfigs_shouldReturnPage() throws Exception {
        PageResponse<TenantConfigEntity> page = new PageResponse<>();
        page.setPage(1);
        page.setPageSize(10);
        page.setTotal(0);
        page.setItems(java.util.List.of());
        given(tenantConfigApplicationService.listConfigs(anyLong(), anyInt(), anyInt())).willReturn(page);

        mockMvc.perform(get("/api/v1/admin/tenant-configs").param("tenantId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
