package org.example.ai_interview.question.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ai_interview.question.domain.InterviewTemplateEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InterviewTemplateMapper extends BaseMapper<InterviewTemplateEntity> {
}
