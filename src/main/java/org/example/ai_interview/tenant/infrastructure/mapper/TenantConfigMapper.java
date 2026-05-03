package org.example.ai_interview.tenant.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.ai_interview.tenant.domain.TenantConfigEntity;

@Mapper
public interface TenantConfigMapper extends BaseMapper<TenantConfigEntity> {
}
