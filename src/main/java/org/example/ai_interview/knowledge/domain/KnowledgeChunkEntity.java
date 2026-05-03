package org.example.ai_interview.knowledge.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 知识切片实体。
 */
@Data
@TableName("knowledge_chunks")
public class KnowledgeChunkEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String chunkCode;
    private Long documentId;
    private Integer chunkIndex;
    private String chunkText;
    private String metadataJson;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
