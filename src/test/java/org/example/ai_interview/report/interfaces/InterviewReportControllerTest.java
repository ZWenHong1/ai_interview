package org.example.ai_interview.report.interfaces;

import org.example.ai_interview.report.application.InterviewReportApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class InterviewReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InterviewReportApplicationService interviewReportApplicationService;

    @Test
    void reportDetail_shouldReturnReport() throws Exception {
        given(interviewReportApplicationService.reportDetail(anyString()))
                .willReturn(Map.of("sessionId", "session-001", "overallScore", 85.0));

        mockMvc.perform(get("/api/v1/interview-sessions/session-001/report"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
