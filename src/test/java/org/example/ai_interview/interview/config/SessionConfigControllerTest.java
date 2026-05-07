package org.example.ai_interview.interview.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class SessionConfigControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SessionConfigApplicationService sessionConfigApplicationService;

    @Test
    void getConfig_shouldReturnConfig() throws Exception {
        SessionConfigEntity entity = new SessionConfigEntity();
        entity.setId(1L);
        entity.setSessionId(1L);
        entity.setProviderCode("openai");
        given(sessionConfigApplicationService.getSessionConfig(anyLong())).willReturn(entity);

        mockMvc.perform(get("/api/v1/interview-sessions/1/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
