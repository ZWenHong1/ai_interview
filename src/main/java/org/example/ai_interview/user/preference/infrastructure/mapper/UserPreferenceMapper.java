package org.example.ai_interview.user.preference.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.ai_interview.user.preference.domain.UserPreferenceEntity;

@Mapper
public interface UserPreferenceMapper extends BaseMapper<UserPreferenceEntity> {
}
