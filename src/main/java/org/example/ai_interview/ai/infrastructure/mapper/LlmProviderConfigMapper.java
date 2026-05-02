package org.example.ai_interview.ai.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ai_interview.ai.domain.LlmProviderConfigEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LlmProviderConfigMapper extends BaseMapper<LlmProviderConfigEntity> {
}
