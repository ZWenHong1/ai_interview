package org.example.ai_interview.export.itext;

import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.export.ExportGateway;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/*
 * iText + Apache POI 导出网关实现。
 *
 * CTO 视角：
 * PDF 使用 iText，Excel 使用 Apache POI，都是成熟稳定的库。
 */
@Component
public class ItextExportGateway implements ExportGateway {

    @Override
    public byte[] exportPdf(Object data, String templateName) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            PdfFont font = PdfFontFactory.createFont("STSong-Light", "UniGB-UCS2-H");
            document.setFont(font);

            document.add(new Paragraph(templateName).setFontSize(18).setBold().setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("\n"));

            if (data instanceof List<?> list && !list.isEmpty()) {
                Object firstItem = list.get(0);
                Field[] fields = firstItem.getClass().getDeclaredFields();

                Table table = new Table(UnitValue.createPercentArray(fields.length)).useAllAvailableWidth();
                table.setBackgroundColor(new DeviceRgb(240, 240, 240));

                for (Field field : fields) {
                    field.setAccessible(true);
                    com.itextpdf.layout.element.Cell cell = new com.itextpdf.layout.element.Cell().add(new Paragraph(field.getName())).setBold();
                    table.addHeaderCell(cell);
                }

                for (Object item : list) {
                    for (Field field : fields) {
                        field.setAccessible(true);
                        Object value = field.get(item);
                        table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.valueOf(value != null ? value : ""))));
                    }
                }

                document.add(table);
            } else if (data instanceof Map<?, ?> map) {
                Table table = new Table(UnitValue.createPercentArray(2)).useAllAvailableWidth();
                table.setBackgroundColor(new DeviceRgb(240, 240, 240));

                table.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("字段")).setBold());
                table.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("值")).setBold());

                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.valueOf(entry.getKey()))));
                    table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.valueOf(entry.getValue()))));
                }

                document.add(table);
            }

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("PDF_EXPORT_FAILED", "PDF 导出失败: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public byte[] exportExcel(Object data, String sheetName) {
        try {
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet(sheetName);

            if (data instanceof List<?> list && !list.isEmpty()) {
                Object firstItem = list.get(0);
                Field[] fields = firstItem.getClass().getDeclaredFields();

                Row headerRow = sheet.createRow(0);
                CellStyle headerStyle = workbook.createCellStyle();
                Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                headerStyle.setFont(headerFont);
                headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

                for (int i = 0; i < fields.length; i++) {
                    org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                    cell.setCellValue(fields[i].getName());
                    cell.setCellStyle(headerStyle);
                }

                int rowNum = 1;
                for (Object item : list) {
                    Row row = sheet.createRow(rowNum++);
                    for (int i = 0; i < fields.length; i++) {
                        fields[i].setAccessible(true);
                        Object value = fields[i].get(item);
                        org.apache.poi.ss.usermodel.Cell cell = row.createCell(i);
                        cell.setCellValue(String.valueOf(value != null ? value : ""));
                    }
                }
            } else if (data instanceof Map<?, ?> map) {
                Row headerRow = sheet.createRow(0);
                headerRow.createCell(0).setCellValue("字段");
                headerRow.createCell(1).setCellValue("值");

                int rowNum = 1;
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(String.valueOf(entry.getKey()));
                    row.createCell(1).setCellValue(String.valueOf(entry.getValue()));
                }
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            workbook.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("EXCEL_EXPORT_FAILED", "Excel 导出失败: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
