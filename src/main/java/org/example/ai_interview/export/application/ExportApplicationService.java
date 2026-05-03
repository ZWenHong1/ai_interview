package org.example.ai_interview.export.application;

import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.export.ExportGateway;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/*
 * 导出应用服务。
 *
 * CTO 视角：
 * 导出服务支持报告、候选人列表等数据的 PDF 和 Excel 导出。
 */
@Service
public class ExportApplicationService {

    private final ExportGateway exportGateway;
    private final AuditLogApplicationService auditLogApplicationService;

    public ExportApplicationService(ExportGateway exportGateway, AuditLogApplicationService auditLogApplicationService) {
        this.exportGateway = exportGateway;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    /*
     * 导出面试报告为 PDF。
     *
     * @param reportData 报告数据
     * @return PDF 字节数组
     */
    public byte[] exportReportPdf(Map<String, Object> reportData) {
        auditLogApplicationService.record(
                SecurityUtils.currentUsername(),
                SecurityUtils.currentRole(),
                "EXPORT_PDF",
                "REPORT",
                null,
                "导出面试报告 PDF"
        );
        return exportGateway.exportPdf(reportData, "面试报告");
    }

    /*
     * 导出面试报告为 Excel。
     *
     * @param reportData 报告数据
     * @return Excel 字节数组
     */
    public byte[] exportReportExcel(Map<String, Object> reportData) {
        auditLogApplicationService.record(
                SecurityUtils.currentUsername(),
                SecurityUtils.currentRole(),
                "EXPORT_EXCEL",
                "REPORT",
                null,
                "导出面试报告 Excel"
        );
        return exportGateway.exportExcel(reportData, "面试报告");
    }

    /*
     * 导出候选人为 Excel。
     *
     * @param candidates 候选人列表
     * @return Excel 字节数组
     */
    public byte[] exportCandidatesExcel(List<?> candidates) {
        auditLogApplicationService.record(
                SecurityUtils.currentUsername(),
                SecurityUtils.currentRole(),
                "EXPORT_EXCEL",
                "CANDIDATES",
                null,
                "导出候选人列表 Excel"
        );
        return exportGateway.exportExcel(candidates, "候选人列表");
    }
}
