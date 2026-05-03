package org.example.ai_interview.storage.minio;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/*
 * MinIO 配置属性。
 *
 * CTO 视角：
 * MinIO 作为 S3 兼容的对象存储，用于录音文件、文档等二进制文件存储。
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.minio")
public class MinioProperties {

    /* MinIO 服务地址 */
    private String endpoint = "http://localhost:9000";

    /* 访问密钥 */
    private String accessKey = "minioadmin";

    /* 密钥 */
    private String secretKey = "minioadmin";

    /* 存储桶名称 */
    private String bucketName = "ai-interview";
}
