package org.example.ai_interview.knowledge.interfaces;

import org.example.ai_interview.knowledge.application.KnowledgeDocumentImportApplicationService;
import org.example.ai_interview.knowledge.domain.EmbeddingDocumentEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

/*
 * 知识文件上传接口测试。
 *
 * CTO 视角：
 * 这里重点验证接口契约和 multipart 组装是否稳定，
 * 不把文件解析细节泄漏到 Controller 测试里。
 */
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class KnowledgeUploadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private KnowledgeDocumentImportApplicationService knowledgeDocumentImportApplicationService;

    @MockBean
    private org.example.ai_interview.knowledge.application.KnowledgeApplicationService knowledgeApplicationService;

    @Test
    void uploadDocument_shouldReturnImportedDocument() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "java-backend-followup.md",
                MediaType.TEXT_PLAIN_VALUE,
                "慢查询排查时应继续追问执行计划和回表。".getBytes()
        );

        EmbeddingDocumentEntity entity = new EmbeddingDocumentEntity();
        entity.setId(1L);
        entity.setDocumentCode("kb-java-backend-followup-001");
        entity.setDocumentType("KNOWLEDGE");
        entity.setTitle("Java 后端追问知识");
        entity.setTemplateCode("template-java-backend-mid");
        entity.setJobRole("Java后端");
        entity.setStatus("ACTIVE");
        given(knowledgeDocumentImportApplicationService.ingestUploadedDocument(any())).willReturn(entity);

        mockMvc.perform(multipart("/api/v1/admin/knowledge/documents/upload")
                        .file(file)
                        .with(csrf())
                        .param("documentCode", "kb-java-backend-followup-001")
                        .param("documentType", "KNOWLEDGE")
                        .param("title", "Java 后端追问知识")
                        .param("templateCode", "template-java-backend-mid")
                        .param("jobRole", "Java后端")
                        .param("tags", "followup", "mid", "mysql"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is("SUCCESS")))
                .andExpect(jsonPath("$.data.documentCode", is("kb-java-backend-followup-001")))
                .andExpect(jsonPath("$.data.templateCode", is("template-java-backend-mid")));
    }
}
