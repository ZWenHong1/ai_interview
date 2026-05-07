package org.example.ai_interview.ai.interfaces;

import org.example.ai_interview.ai.application.PromptConfigApplicationService;
import org.example.ai_interview.ai.domain.PromptConfigEntity;
import org.example.ai_interview.common.dto.PageResponse;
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
class PromptConfigControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PromptConfigApplicationService promptConfigApplicationService;

    @Test
    void listPromptConfigs_shouldReturnPage() throws Exception {
        PageResponse<PromptConfigEntity> page = new PageResponse<>();
        page.setPage(1);
        page.setPageSize(10);
        page.setTotal(0);
        page.setItems(java.util.List.of());
        given(promptConfigApplicationService.listPromptConfigs(any())).willReturn(page);

        mockMvc.perform(get("/api/v1/admin/prompt-configs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }

    @Test
    void createPromptConfig_shouldReturnCreated() throws Exception {
        PromptConfigEntity entity = new PromptConfigEntity();
        entity.setId(1L);
        entity.setPromptCode("prompt-001");
        given(promptConfigApplicationService.createPromptConfig(any())).willReturn(entity);

        mockMvc.perform(post("/api/v1/admin/prompt-configs")
                        .contentType("application/json")
                        .content("{\"promptCode\":\"prompt-001\",\"promptName\":\"追问 Prompt\",\"promptType\":\"FOLLOW_UP\",\"content\":\"你是一个面试官\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
