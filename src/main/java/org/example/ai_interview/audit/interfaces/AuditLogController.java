package org.example.ai_interview.audit.interfaces;

import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.audit.domain.AuditLogEntity;
import org.example.ai_interview.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
 * 审计日志接口。
 */
@RestController
public class AuditLogController {

    private final AuditLogApplicationService auditLogApplicationService;

    public AuditLogController(AuditLogApplicationService auditLogApplicationService) {
        this.auditLogApplicationService = auditLogApplicationService;
    }

    @GetMapping("/api/v1/audit/logs")
    public ApiResponse<List<AuditLogEntity>> listLogs() {
        return ApiResponse.success(auditLogApplicationService.listLogs());
    }
}
