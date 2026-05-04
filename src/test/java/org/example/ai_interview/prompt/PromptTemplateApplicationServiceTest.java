package org.example.ai_interview.prompt;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.prompt.application.PromptTemplateApplicationService;
import org.example.ai_interview.prompt.domain.PromptTemplateEntity;
import org.example.ai_interview.prompt.infrastructure.mapper.PromptTemplateMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PromptTemplateApplicationServiceTest {

    @Mock
    private PromptTemplateMapper promptTemplateMapper;

    @InjectMocks
    private PromptTemplateApplicationService promptTemplateApplicationService;

    private PromptTemplateEntity testTemplate;

    @BeforeEach
    void setUp() {
        testTemplate = new PromptTemplateEntity();
        testTemplate.setId(1L);
        testTemplate.setTemplateCode("FOLLOW_UP_DEFAULT");
        testTemplate.setTemplateName("默认追问模板");
        testTemplate.setCategory("FOLLOW_UP");
        testTemplate.setSystemPrompt("你是一个专业的面试官");
        testTemplate.setUserPromptTemplate("根据候选人的回答：${answer}，进行追问");
        testTemplate.setVersion(1);
        testTemplate.setStatus("ACTIVE");
        testTemplate.setCreatedAt(LocalDateTime.now());
        testTemplate.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void getTemplate_Success() {
        when(promptTemplateMapper.selectById(eq(1L))).thenReturn(testTemplate);

        PromptTemplateEntity result = promptTemplateApplicationService.getTemplate(1L);

        assertNotNull(result);
        assertEquals("FOLLOW_UP_DEFAULT", result.getTemplateCode());
    }

    @Test
    void getTemplate_NotFound() {
        when(promptTemplateMapper.selectById(eq(999L))).thenReturn(null);

        assertThrows(BusinessException.class, () -> promptTemplateApplicationService.getTemplate(999L));
    }

    @Test
    void getTemplateByCode_Success() {
        when(promptTemplateMapper.selectOne(any())).thenReturn(testTemplate);

        PromptTemplateEntity result = promptTemplateApplicationService.getTemplateByCode("FOLLOW_UP_DEFAULT");

        assertNotNull(result);
        assertEquals("FOLLOW_UP_DEFAULT", result.getTemplateCode());
    }

    @Test
    void createTemplate_Success() {
        when(promptTemplateMapper.selectCount(any())).thenReturn(0L);
        when(promptTemplateMapper.insert(any(PromptTemplateEntity.class))).thenReturn(1);

        PromptTemplateEntity newTemplate = new PromptTemplateEntity();
        newTemplate.setTemplateCode("REPORT_DEFAULT");
        newTemplate.setTemplateName("默认报告模板");
        newTemplate.setCategory("REPORT");
        newTemplate.setSystemPrompt("你是一个专业的评估专家");
        newTemplate.setUserPromptTemplate("请根据面试记录生成报告");

        PromptTemplateEntity result = promptTemplateApplicationService.createTemplate(newTemplate);

        assertNotNull(result);
        assertEquals(1, result.getVersion());
        assertEquals("ACTIVE", result.getStatus());
    }

    @Test
    void createTemplate_Duplicate() {
        when(promptTemplateMapper.selectCount(any())).thenReturn(1L);

        PromptTemplateEntity newTemplate = new PromptTemplateEntity();
        newTemplate.setTemplateCode("FOLLOW_UP_DEFAULT");

        assertThrows(BusinessException.class, () -> promptTemplateApplicationService.createTemplate(newTemplate));
    }

    @Test
    void renderTemplate_Success() {
        when(promptTemplateMapper.selectOne(any())).thenReturn(testTemplate);

        Map<String, String> variables = Map.of("answer", "我有5年Java开发经验");
        Map<String, String> result = promptTemplateApplicationService.renderTemplate("FOLLOW_UP_DEFAULT", variables);

        assertNotNull(result);
        assertTrue(result.get("userPrompt").contains("我有5年Java开发经验"));
    }

    @Test
    void deleteTemplate_Success() {
        when(promptTemplateMapper.selectById(eq(1L))).thenReturn(testTemplate);
        when(promptTemplateMapper.updateById(any(PromptTemplateEntity.class))).thenReturn(1);

        assertDoesNotThrow(() -> promptTemplateApplicationService.deleteTemplate(1L));
        verify(promptTemplateMapper).updateById(any(PromptTemplateEntity.class));
    }
}
