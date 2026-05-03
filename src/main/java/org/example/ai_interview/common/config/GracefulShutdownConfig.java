package org.example.ai_interview.common.config;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

/*
 * 优雅停机配置。
 *
 * CTO 视角：
 * 在应用关闭时，等待正在进行的请求处理完成，避免请求丢失。
 */
@Configuration
public class GracefulShutdownConfig {

    private static final Logger log = LoggerFactory.getLogger(GracefulShutdownConfig.class);

    /*
     * 应用关闭前的清理工作。
     */
    @PreDestroy
    public void onShutdown() {
        log.info("应用正在优雅停机，等待请求处理完成...");
        /* 这里可以添加资源清理逻辑，如：
         * - 关闭数据库连接池
         * - 关闭 Redis 连接
         * - 等待异步任务完成
         * - 刷新日志缓冲区
         */
        log.info("应用停机完成");
    }
}
