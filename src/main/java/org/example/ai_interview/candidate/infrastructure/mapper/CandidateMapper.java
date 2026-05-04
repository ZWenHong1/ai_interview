package org.example.ai_interview.candidate.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.ai_interview.candidate.domain.CandidateEntity;

@Mapper
public interface CandidateMapper extends BaseMapper<CandidateEntity> {
}
