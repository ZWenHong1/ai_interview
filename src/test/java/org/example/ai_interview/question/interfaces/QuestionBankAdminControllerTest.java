package org.example.ai_interview.question.interfaces;

import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.question.application.QuestionBankAdminApplicationService;
import org.example.ai_interview.question.domain.QuestionBankEntity;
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
class QuestionBankAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private QuestionBankAdminApplicationService questionBankAdminApplicationService;

    @Test
    void listQuestions_shouldReturnPage() throws Exception {
        PageResponse<QuestionBankEntity> page = new PageResponse<>();
        page.setPage(1);
        page.setPageSize(10);
        page.setTotal(0);
        page.setItems(java.util.List.of());
        given(questionBankAdminApplicationService.listQuestions(any())).willReturn(page);

        mockMvc.perform(get("/api/v1/admin/question-banks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }

    @Test
    void createQuestion_shouldReturnCreated() throws Exception {
        QuestionBankEntity entity = new QuestionBankEntity();
        entity.setId(1L);
        entity.setQuestionCode("q-001");
        given(questionBankAdminApplicationService.createQuestion(any())).willReturn(entity);

        mockMvc.perform(post("/api/v1/admin/question-banks")
                        .contentType("application/json")
                        .content("{\"questionCode\":\"q-001\",\"jobRole\":\"Java后端\",\"difficulty\":\"MEDIUM\",\"questionType\":\"BASIC\",\"content\":\"什么是索引？\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
