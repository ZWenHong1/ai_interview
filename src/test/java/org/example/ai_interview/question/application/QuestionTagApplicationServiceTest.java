package org.example.ai_interview.question.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.question.domain.QuestionTagEntity;
import org.example.ai_interview.question.infrastructure.mapper.QuestionTagMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class QuestionTagApplicationServiceTest {

    @Test
    void createTag_shouldRejectDuplicateCode() {
        QuestionTagMapper mapper = mock(QuestionTagMapper.class);
        when(mapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        QuestionTagApplicationService service = new QuestionTagApplicationService(mapper);
        QuestionTagEntity tag = new QuestionTagEntity();
        tag.setTagCode("mysql-index");
        tag.setTagName("MySQL 索引");
        tag.setTagGroup("database");

        BusinessException ex = assertThrows(BusinessException.class, () -> service.createTag(tag));
        assertEquals("QUESTION_TAG_EXISTS", ex.getCode());
    }

    @Test
    void createTag_shouldInsertWhenCodeUnique() {
        QuestionTagMapper mapper = mock(QuestionTagMapper.class);
        when(mapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(mapper.insert(any(QuestionTagEntity.class))).thenAnswer(invocation -> {
            QuestionTagEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return 1;
        });

        QuestionTagApplicationService service = new QuestionTagApplicationService(mapper);
        QuestionTagEntity tag = new QuestionTagEntity();
        tag.setTagCode("mysql-index");
        tag.setTagName("MySQL 索引");
        tag.setTagGroup("database");

        QuestionTagEntity result = service.createTag(tag);
        assertEquals(1L, result.getId());
        assertNotNull(result.getCreatedAt());
        verify(mapper).insert(any(QuestionTagEntity.class));
    }

    @Test
    void getTag_shouldThrowWhenNotFound() {
        QuestionTagMapper mapper = mock(QuestionTagMapper.class);
        when(mapper.selectById(999L)).thenReturn(null);

        QuestionTagApplicationService service = new QuestionTagApplicationService(mapper);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.getTag(999L));
        assertEquals("QUESTION_TAG_NOT_FOUND", ex.getCode());
    }

    @Test
    void deleteTag_shouldDeleteExistingTag() {
        QuestionTagMapper mapper = mock(QuestionTagMapper.class);
        QuestionTagEntity existing = new QuestionTagEntity();
        existing.setId(1L);
        when(mapper.selectById(1L)).thenReturn(existing);
        when(mapper.deleteById(1L)).thenReturn(1);

        QuestionTagApplicationService service = new QuestionTagApplicationService(mapper);
        assertDoesNotThrow(() -> service.deleteTag(1L));
        verify(mapper).deleteById(1L);
    }
}
