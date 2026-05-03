package org.example.ai_interview.rbac.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.ai_interview.rbac.domain.MenuEntity;

@Mapper
public interface MenuMapper extends BaseMapper<MenuEntity> {
}
