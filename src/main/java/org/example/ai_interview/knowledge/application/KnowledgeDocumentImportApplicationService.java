package org.example.ai_interview.knowledge.application;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.knowledge.domain.EmbeddingDocumentEntity;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeDocumentUploadRequest;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeDocumentUpsertRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/*
 * 知识文件导入应用服务。
 *
 * CTO 视角：
 * 文件上传属于协议输入的一种变体，真正的知识导入事实仍然复用统一的 ingestDocument 链路。
 */
@Service
public class KnowledgeDocumentImportApplicationService {

    /*
     * 支持的文本类后缀。
     *
     * 说明：
     * 当前先支持最稳定、最常见的知识文件类型，避免在没有可靠解析器时贸然支持复杂二进制格式。
     */
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of(
            "txt", "md", "markdown", "csv", "json", "log", "yaml", "yml", "xml", "properties", "docx", "pdf"
    );

    /*
     * 知识应用服务。
     *
     * 说明：
     * 上传导入最终仍然复用已有知识入库与向量写入逻辑。
     */
    private final KnowledgeApplicationService knowledgeApplicationService;

    /*
     * 构造知识文件导入应用服务。
     *
     * @param knowledgeApplicationService 知识应用服务
     */
    public KnowledgeDocumentImportApplicationService(KnowledgeApplicationService knowledgeApplicationService) {
        /* 保存底层知识导入依赖。 */
        this.knowledgeApplicationService = knowledgeApplicationService;
    }

    /*
     * 导入上传的知识文件。
     *
     * @param request 文件上传请求
     * @return 导入后的文档实体
     */
    public EmbeddingDocumentEntity ingestUploadedDocument(KnowledgeDocumentUploadRequest request) {
        /* 校验上传请求对象不能为空。 */
        if (request == null) {
            throw new BusinessException("KNOWLEDGE_FILE_INVALID", "知识文件上传请求不能为空", HttpStatus.BAD_REQUEST);
        }

        /* 校验业务字段和文件本体。 */
        validateRequest(request);

        /* 从上传文件中抽取文本内容。 */
        String content = extractTextContent(request.file());

        /* 复用既有知识导入请求模型，保持入库链路统一。 */
        KnowledgeDocumentUpsertRequest upsertRequest = new KnowledgeDocumentUpsertRequest();
        upsertRequest.setDocumentCode(request.documentCode());
        upsertRequest.setDocumentType(request.documentType());
        upsertRequest.setTitle(request.title());
        upsertRequest.setSourceUri(request.sourceUri());
        upsertRequest.setTemplateCode(request.templateCode());
        upsertRequest.setJobRole(request.jobRole());
        upsertRequest.setTags(normalizeTags(request.tags()));
        upsertRequest.setContent(content);
        return knowledgeApplicationService.ingestDocument(upsertRequest);
    }

    /*
     * 校验上传请求。
     *
     * @param request 上传请求
     */
    private void validateRequest(KnowledgeDocumentUploadRequest request) {
        /* 文档编码不能为空。 */
        if (!StringUtils.hasText(request.documentCode())) {
            throw new BusinessException("KNOWLEDGE_FILE_INVALID", "documentCode 不能为空", HttpStatus.BAD_REQUEST);
        }

        /* 文档类型不能为空。 */
        if (!StringUtils.hasText(request.documentType())) {
            throw new BusinessException("KNOWLEDGE_FILE_INVALID", "documentType 不能为空", HttpStatus.BAD_REQUEST);
        }

        /* 文档标题不能为空。 */
        if (!StringUtils.hasText(request.title())) {
            throw new BusinessException("KNOWLEDGE_FILE_INVALID", "title 不能为空", HttpStatus.BAD_REQUEST);
        }

        /* 上传文件不能为空。 */
        if (request.file() == null || request.file().isEmpty()) {
            throw new BusinessException("KNOWLEDGE_FILE_INVALID", "知识文件不能为空", HttpStatus.BAD_REQUEST);
        }
    }

    /*
     * 从上传文件中抽取文本内容。
     *
     * @param file 上传文件
     * @return 文本内容
     */
    private String extractTextContent(MultipartFile file) {
        /* 检查文件后缀是否属于当前支持范围。 */
        String extension = resolveExtension(file.getOriginalFilename());
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(
                    "KNOWLEDGE_FILE_UNSUPPORTED",
                    "当前仅支持 txt/md/csv/json/log/yaml/yml/xml/properties/docx/pdf 等知识文件",
                    HttpStatus.BAD_REQUEST
            );
        }

        try {
            /* 根据文件类型选择对应的文本抽取器。 */
            String content = switch (extension) {
                case "docx" -> extractDocxText(file);
                case "pdf" -> extractPdfText(file);
                default -> extractPlainText(file);
            };
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("KNOWLEDGE_FILE_INVALID", "知识文件内容不能为空", HttpStatus.BAD_REQUEST);
            }
            return content.trim();
        } catch (BusinessException exception) {
            /* 业务异常直接上抛。 */
            throw exception;
        } catch (Exception exception) {
            /* 文件读取失败时统一包装为业务错误。 */
            throw new BusinessException("KNOWLEDGE_FILE_INVALID", "知识文件读取失败: " + exception.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    /*
     * 提取纯文本类文件内容。
     *
     * @param file 上传文件
     * @return 文本内容
     * @throws Exception 文件读取异常
     */
    private String extractPlainText(MultipartFile file) throws Exception {
        /* 当前采用 UTF-8 读取纯文本类知识文件。 */
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }

    /*
     * 提取 docx 文件内容。
     *
     * @param file 上传文件
     * @return 文本内容
     * @throws Exception 文件读取异常
     */
    private String extractDocxText(MultipartFile file) throws Exception {
        /* 使用 Apache POI 提取 Word 段落文本。 */
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(file.getBytes()))) {
            StringBuilder builder = new StringBuilder();
            document.getParagraphs().forEach(paragraph -> {
                String text = paragraph.getText();
                if (StringUtils.hasText(text)) {
                    if (builder.length() > 0) {
                        builder.append(System.lineSeparator());
                    }
                    builder.append(text.trim());
                }
            });
            return builder.toString();
        }
    }

    /*
     * 提取 pdf 文件内容。
     *
     * @param file 上传文件
     * @return 文本内容
     * @throws Exception 文件读取异常
     */
    private String extractPdfText(MultipartFile file) throws Exception {
        /* 使用 PDFBox 提取 PDF 中的可见文本内容。 */
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper textStripper = new PDFTextStripper();
            return textStripper.getText(document);
        }
    }

    /*
     * 解析文件后缀。
     *
     * @param originalFilename 原始文件名
     * @return 小写后缀
     */
    private String resolveExtension(String originalFilename) {
        /* 文件名为空时直接返回空后缀。 */
        if (!StringUtils.hasText(originalFilename)) {
            return "";
        }

        /* 没有点号时视为无后缀。 */
        int lastDotIndex = originalFilename.lastIndexOf('.');
        if (lastDotIndex < 0 || lastDotIndex == originalFilename.length() - 1) {
            return "";
        }

        /* 返回小写标准后缀。 */
        return originalFilename.substring(lastDotIndex + 1).toLowerCase(Locale.ROOT);
    }

    /*
     * 标准化标签列表。
     *
     * @param tags 原始标签
     * @return 标准化标签
     */
    private List<String> normalizeTags(List<String> tags) {
        /* 没有标签时返回空列表。 */
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        /* 去空、去重并统一小写。 */
        return tags.stream()
                .filter(item -> item != null && !item.isBlank())
                .map(item -> item.trim().toLowerCase(Locale.ROOT))
                .distinct()
                .toList();
    }
}
