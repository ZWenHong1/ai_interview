package org.example.ai_interview.export.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.ai_interview.export.application.ExportApplicationService;
import org.example.ai_interview.report.application.InterviewReportApplicationService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/*
 * 导出管理 REST 接口。
 *
 * CTO 视角：
 * 导出接口支持面试报告和候选人数据的 PDF/Excel 导出。
 */
@Tag(name = "数据导出", description = "面试报告和候选人数据的 PDF/Excel 导出")
@RestController
@RequestMapping("/api/v1/export")
public class ExportController {

    private final ExportApplicationService exportApplicationService;
    private final InterviewReportApplicationService interviewReportApplicationService;

    public ExportController(
            ExportApplicationService exportApplicationService,
            InterviewReportApplicationService interviewReportApplicationService
    ) {
        this.exportApplicationService = exportApplicationService;
        this.interviewReportApplicationService = interviewReportApplicationService;
    }

    @Operation(summary = "导出面试报告为 PDF")
    @GetMapping("/reports/{sessionId}/pdf")
    public ResponseEntity<byte[]> exportReportPdf(
            @Parameter(description = "会话 ID") @PathVariable Long sessionId) {
        Map<String, Object> reportData = interviewReportApplicationService.reportDetail(String.valueOf(sessionId));
        byte[] pdfBytes = exportApplicationService.exportReportPdf(reportData);

        String filename = URLEncoder.encode("面试报告_" + sessionId + ".pdf", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @Operation(summary = "导出面试报告为 Excel")
    @GetMapping("/reports/{sessionId}/excel")
    public ResponseEntity<byte[]> exportReportExcel(
            @Parameter(description = "会话 ID") @PathVariable Long sessionId) {
        Map<String, Object> reportData = interviewReportApplicationService.reportDetail(String.valueOf(sessionId));
        byte[] excelBytes = exportApplicationService.exportReportExcel(reportData);

        String filename = URLEncoder.encode("面试报告_" + sessionId + ".xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelBytes);
    }
}
