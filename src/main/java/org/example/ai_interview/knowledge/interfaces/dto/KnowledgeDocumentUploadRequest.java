package org.example.ai_interview.knowledge.interfaces.dto;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/*
 * 知识文件上传请求对象。
 *
 * CTO 视角：
 * multipart 请求的协议字段和应用层导入参数应该先收敛成稳定对象，
 * 避免 Controller 直接把零散参数传给底层服务。
 */
public record KnowledgeDocumentUploadRequest(
        String documentCode,
        String documentType,
        String title,
        String sourceUri,
        String templateCode,
        String jobRole,
        List<String> tags,
        MultipartFile file
) {
}
