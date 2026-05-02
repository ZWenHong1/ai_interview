package org.example.ai_interview.ai.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ai_interview.ai.domain.PromptConfigEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PromptConfigMapper extends BaseMapper<PromptConfigEntity> {
}
