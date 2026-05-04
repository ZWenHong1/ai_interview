package org.example.ai_interview.recording.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.ai_interview.recording.domain.InterviewRecordingEntity;

@Mapper
public interface InterviewRecordingMapper extends BaseMapper<InterviewRecordingEntity> {
}
