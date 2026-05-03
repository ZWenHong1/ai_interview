package org.example.ai_interview.export;

import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.export.application.ExportApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExportApplicationServiceTest {

    @Mock
    private ExportGateway exportGateway;

    @Mock
    private AuditLogApplicationService auditLogApplicationService;

    @InjectMocks
    private ExportApplicationService exportApplicationService;

    @Test
    void exportReportPdf_Success() {
        when(exportGateway.exportPdf(any(), anyString())).thenReturn(new byte[]{1, 2, 3});

        Map<String, Object> reportData = Map.of(
                "overallScore", 85.5,
                "overallLevel", "良好",
                "summary", "候选人表现良好"
        );

        byte[] result = exportApplicationService.exportReportPdf(reportData);

        assertNotNull(result);
        assertEquals(3, result.length);
        verify(exportGateway).exportPdf(any(), eq("面试报告"));
    }

    @Test
    void exportReportExcel_Success() {
        when(exportGateway.exportExcel(any(), anyString())).thenReturn(new byte[]{1, 2, 3, 4});

        Map<String, Object> reportData = Map.of(
                "overallScore", 85.5,
                "overallLevel", "良好"
        );

        byte[] result = exportApplicationService.exportReportExcel(reportData);

        assertNotNull(result);
        assertEquals(4, result.length);
        verify(exportGateway).exportExcel(any(), eq("面试报告"));
    }

    @Test
    void exportCandidatesExcel_Success() {
        when(exportGateway.exportExcel(any(), anyString())).thenReturn(new byte[]{1, 2, 3, 4, 5});

        List<Map<String, Object>> candidates = List.of(
                Map.of("id", 1, "name", "张三"),
                Map.of("id", 2, "name", "李四")
        );

        byte[] result = exportApplicationService.exportCandidatesExcel(candidates);

        assertNotNull(result);
        assertEquals(5, result.length);
        verify(exportGateway).exportExcel(any(), eq("候选人列表"));
    }
}
