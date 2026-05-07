package org.example.ai_interview.knowledge.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 向量原始文档实体。
 */
@Data
@TableName("embedding_documents")
public class EmbeddingDocumentEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String documentCode;
    private String documentType;
    private String title;
    private String sourceUri;
    private Long tenantId;
    private String templateCode;
    private String jobRole;
    private String tagsJson;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
