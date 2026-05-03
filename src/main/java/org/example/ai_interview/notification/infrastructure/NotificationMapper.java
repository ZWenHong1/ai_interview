package org.example.ai_interview.notification.infrastructure;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.ai_interview.notification.domain.NotificationEntity;

@Mapper
public interface NotificationMapper extends BaseMapper<NotificationEntity> {
}
