package org.example.ai_interview.storage.minio;

import io.minio.*;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/*
 * MinIO 存储服务。
 *
 * CTO 视角：
 * 封装 MinIO 操作，提供文件上传、下载、预签名 URL 等能力。
 * 支持录音文件、文档等二进制文件存储。
 */
@Service
public class MinioService {

    private final MinioProperties properties;
    private MinioClient minioClient;

    public MinioService(MinioProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    public void init() {
        /* 构建 MinIO 客户端 */
        minioClient = MinioClient.builder()
                .endpoint(properties.getEndpoint())
                .credentials(properties.getAccessKey(), properties.getSecretKey())
                .build();

        /* 确保存储桶存在 */
        ensureBucketExists();
    }

    /*
     * 确保存储桶存在，不存在则创建。
     */
    private void ensureBucketExists() {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(properties.getBucketName())
                    .build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder()
                        .bucket(properties.getBucketName())
                        .build());
            }
        } catch (Exception e) {
            /* 存储桶创建失败时记录日志，不影响启动 */
        }
    }

    /*
     * 上传文件。
     *
     * @param file 文件
     * @param directory 目录（如 recordings/documents）
     * @return 文件访问路径
     */
    public String uploadFile(MultipartFile file, String directory) {
        try {
            /* 生成唯一文件名 */
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String objectName = directory + "/" + UUID.randomUUID() + extension;

            /* 上传文件到 MinIO */
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(properties.getBucketName())
                    .object(objectName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            /* 返回文件访问路径 */
            return properties.getEndpoint() + "/" + properties.getBucketName() + "/" + objectName;
        } catch (Exception e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    /*
     * 下载文件。
     *
     * @param objectName 对象名称
     * @return 文件输入流
     */
    public InputStream downloadFile(String objectName) {
        try {
            return minioClient.getObject(GetObjectArgs.builder()
                    .bucket(properties.getBucketName())
                    .object(objectName)
                    .build());
        } catch (Exception e) {
            throw new RuntimeException("文件下载失败: " + e.getMessage(), e);
        }
    }

    /*
     * 生成预签名 URL（用于临时访问）。
     *
     * @param objectName 对象名称
     * @param expiry 过期时间（分钟）
     * @return 预签名 URL
     */
    public String getPresignedUrl(String objectName, int expiry) {
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(properties.getBucketName())
                    .object(objectName)
                    .expiry(expiry, TimeUnit.MINUTES)
                    .build());
        } catch (Exception e) {
            throw new RuntimeException("生成预签名 URL 失败: " + e.getMessage(), e);
        }
    }

    /*
     * 删除文件。
     *
     * @param objectName 对象名称
     */
    public void deleteFile(String objectName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(properties.getBucketName())
                    .object(objectName)
                    .build());
        } catch (Exception e) {
            throw new RuntimeException("文件删除失败: " + e.getMessage(), e);
        }
    }
}
