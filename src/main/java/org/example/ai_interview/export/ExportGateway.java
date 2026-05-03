package org.example.ai_interview.export;

/*
 * 导出网关接口。
 *
 * CTO 视角：
 * 导出网关支持 PDF 和 Excel 格式，用于报告导出和数据分析。
 */
public interface ExportGateway {

    /*
     * 导出 PDF。
     *
     * @param data 数据
     * @param templateName 模板名称
     * @return PDF 字节数组
     */
    byte[] exportPdf(Object data, String templateName);

    /*
     * 导出 Excel。
     *
     * @param data 数据
     * @param sheetName 工作表名称
     * @return Excel 字节数组
     */
    byte[] exportExcel(Object data, String sheetName);
}
