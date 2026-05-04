package org.example.ai_interview.prompt.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.ai_interview.prompt.domain.PromptTemplateEntity;

@Mapper
public interface PromptTemplateMapper extends BaseMapper<PromptTemplateEntity> {
}
