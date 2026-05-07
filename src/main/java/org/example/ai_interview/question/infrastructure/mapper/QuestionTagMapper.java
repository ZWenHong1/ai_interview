package org.example.ai_interview.question.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.ai_interview.question.domain.QuestionTagEntity;

@Mapper
public interface QuestionTagMapper extends BaseMapper<QuestionTagEntity> {
}
