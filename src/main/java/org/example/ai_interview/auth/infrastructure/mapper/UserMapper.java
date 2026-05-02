package org.example.ai_interview.auth.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ai_interview.auth.domain.UserEntity;
import org.apache.ibatis.annotations.Mapper;

/*
 * 用户 Mapper。
 */
@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {
}
