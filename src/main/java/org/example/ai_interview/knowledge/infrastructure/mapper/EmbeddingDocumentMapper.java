package org.example.ai_interview.knowledge.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.ai_interview.knowledge.domain.EmbeddingDocumentEntity;

@Mapper
public interface EmbeddingDocumentMapper extends BaseMapper<EmbeddingDocumentEntity> {
}
