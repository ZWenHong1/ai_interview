package org.example.ai_interview.knowledge.application;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.knowledge.domain.EmbeddingDocumentEntity;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeDocumentUploadRequest;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeDocumentUpsertRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.io.ByteArrayOutputStream;

/*
 * 知识文件导入应用服务测试。
 *
 * CTO 视角：
 * 这里验证的是文件上传编排、类型校验和文本抽取是否正确，
 * 而不是底层向量入库细节。
 */
class KnowledgeDocumentImportApplicationServiceTest {

    /*
     * 文本类文件应该被解析并委托到现有知识导入链路。
     */
    @Test
    void ingestUploadedDocument_shouldConvertTextFileToUpsertRequest() {
        /* 准备底层知识应用服务桩。 */
        KnowledgeApplicationService knowledgeApplicationService = mock(KnowledgeApplicationService.class);
        KnowledgeDocumentImportApplicationService service = new KnowledgeDocumentImportApplicationService(knowledgeApplicationService);

        /* 准备上传文件和返回文档。 */
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "java-backend-followup.md",
                MediaType.TEXT_PLAIN_VALUE,
                "慢查询排查时应继续追问执行计划和回表。".getBytes()
        );
        EmbeddingDocumentEntity entity = new EmbeddingDocumentEntity();
        entity.setDocumentCode("kb-java-backend-followup-001");
        given(knowledgeApplicationService.ingestDocument(any(KnowledgeDocumentUpsertRequest.class))).willReturn(entity);

        /* 调用上传导入。 */
        EmbeddingDocumentEntity result = service.ingestUploadedDocument(new KnowledgeDocumentUploadRequest(
                "kb-java-backend-followup-001",
                "KNOWLEDGE",
                "Java 后端追问知识",
                "local://kb",
                "template-java-backend-mid",
                "Java后端",
                java.util.List.of("followup", "mid"),
                file
        ));

        /* 断言委托成功。 */
        assertEquals("kb-java-backend-followup-001", result.getDocumentCode());
        verify(knowledgeApplicationService).ingestDocument(any(KnowledgeDocumentUpsertRequest.class));
    }

    /*
     * docx 文件应该被解析成文本并委托到底层导入链路。
     *
     * @throws Exception 文档构造异常
     */
    @Test
    void ingestUploadedDocument_shouldSupportDocxFile() throws Exception {
        /* 准备底层知识应用服务桩。 */
        KnowledgeApplicationService knowledgeApplicationService = mock(KnowledgeApplicationService.class);
        KnowledgeDocumentImportApplicationService service = new KnowledgeDocumentImportApplicationService(knowledgeApplicationService);

        /* 构造最小 docx 文档内容。 */
        byte[] docxBytes = buildDocxBytes("执行计划和回表需要重点追问。");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "knowledge.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                docxBytes
        );
        EmbeddingDocumentEntity entity = new EmbeddingDocumentEntity();
        entity.setDocumentCode("kb-docx-001");
        given(knowledgeApplicationService.ingestDocument(any(KnowledgeDocumentUpsertRequest.class))).willReturn(entity);

        /* 调用上传导入。 */
        EmbeddingDocumentEntity result = service.ingestUploadedDocument(new KnowledgeDocumentUploadRequest(
                "kb-docx-001",
                "KNOWLEDGE",
                "Docx 知识",
                null,
                null,
                null,
                java.util.List.of(),
                file
        ));

        /* 断言成功走到统一导入链路。 */
        assertEquals("kb-docx-001", result.getDocumentCode());
        verify(knowledgeApplicationService).ingestDocument(any(KnowledgeDocumentUpsertRequest.class));
    }

    /*
     * pdf 文件应该被解析成文本并委托到底层导入链路。
     *
     * @throws Exception 文档构造异常
     */
    @Test
    void ingestUploadedDocument_shouldSupportPdfFile() throws Exception {
        /* 准备底层知识应用服务桩。 */
        KnowledgeApplicationService knowledgeApplicationService = mock(KnowledgeApplicationService.class);
        KnowledgeDocumentImportApplicationService service = new KnowledgeDocumentImportApplicationService(knowledgeApplicationService);

        /* 构造最小 pdf 文档内容。 */
        byte[] pdfBytes = buildPdfBytes("Execution plan and lookup should be traced.");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "knowledge.pdf",
                "application/pdf",
                pdfBytes
        );
        EmbeddingDocumentEntity entity = new EmbeddingDocumentEntity();
        entity.setDocumentCode("kb-pdf-001");
        given(knowledgeApplicationService.ingestDocument(any(KnowledgeDocumentUpsertRequest.class))).willReturn(entity);

        /* 调用上传导入。 */
        EmbeddingDocumentEntity result = service.ingestUploadedDocument(new KnowledgeDocumentUploadRequest(
                "kb-pdf-001",
                "KNOWLEDGE",
                "Pdf 知识",
                null,
                null,
                null,
                java.util.List.of(),
                file
        ));

        /* 断言成功走到统一导入链路。 */
        assertEquals("kb-pdf-001", result.getDocumentCode());
        verify(knowledgeApplicationService).ingestDocument(any(KnowledgeDocumentUpsertRequest.class));
    }

    /*
     * 不支持的文件类型应该返回明确业务错误。
     */
    @Test
    void ingestUploadedDocument_shouldRejectUnsupportedFileType() {
        /* 准备导入服务。 */
        KnowledgeApplicationService knowledgeApplicationService = mock(KnowledgeApplicationService.class);
        KnowledgeDocumentImportApplicationService service = new KnowledgeDocumentImportApplicationService(knowledgeApplicationService);

        /* 准备一个不支持的二进制文件。 */
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "knowledge.exe",
                MediaType.APPLICATION_OCTET_STREAM_VALUE,
                new byte[]{1, 2, 3}
        );

        /* 调用并断言抛出业务异常。 */
        BusinessException exception = assertThrows(BusinessException.class, () -> service.ingestUploadedDocument(new KnowledgeDocumentUploadRequest(
                "kb-invalid-001",
                "KNOWLEDGE",
                "非法知识文件",
                null,
                null,
                null,
                java.util.List.of(),
                file
        )));
        assertEquals("KNOWLEDGE_FILE_UNSUPPORTED", exception.getCode());
    }

    /*
     * 构造最小 docx 文件字节。
     *
     * @param text 文本内容
     * @return docx 字节
     * @throws Exception 文档构造异常
     */
    private byte[] buildDocxBytes(String text) throws Exception {
        /* 使用 POI 构造一个只含一段文本的最小 Word 文档。 */
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            XWPFParagraph paragraph = document.createParagraph();
            paragraph.createRun().setText(text);
            document.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /*
     * 构造最小 pdf 文件字节。
     *
     * @param text 文本内容
     * @return pdf 字节
     * @throws Exception 文档构造异常
     */
    private byte[] buildPdfBytes(String text) throws Exception {
        /* 使用 PDFBox 构造一个只含一段文本的最小 PDF 文档。 */
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                contentStream.newLineAtOffset(50, 700);
                contentStream.showText(text);
                contentStream.endText();
            }
            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }
}
