package org.example.ai_interview.audit.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.audit.domain.AuditLogEntity;
import org.example.ai_interview.audit.infrastructure.mapper.AuditLogMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/*
 * 审计日志应用服务。
 */
@Service
public class AuditLogApplicationService {

    private final AuditLogMapper auditLogMapper;

    public AuditLogApplicationService(AuditLogMapper auditLogMapper) {
        /* 保存审计日志 Mapper。 */
        this.auditLogMapper = auditLogMapper;
    }

    public void record(String operatorUsername, String operatorRole, String actionType, String targetType, String targetId, String detail) {
        /* 构造审计日志实体。 */
        AuditLogEntity log = new AuditLogEntity();
        log.setOperatorUsername(operatorUsername);
        log.setOperatorRole(operatorRole);
        log.setActionType(actionType);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(detail);
        auditLogMapper.insert(log);
    }

    public List<AuditLogEntity> listLogs() {
        /* 按最新时间倒序返回审计日志。 */
        return auditLogMapper.selectList(new LambdaQueryWrapper<AuditLogEntity>().orderByDesc(AuditLogEntity::getId));
    }
}
