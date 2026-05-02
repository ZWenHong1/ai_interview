package org.example.ai_interview.ai.infrastructure;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/*
 * OpenAI 配置注册类。
 *
 * CTO 视角：
 * 将 AI 配置属性显式注册，避免把配置散落在业务代码中。
 */
@Configuration
@EnableConfigurationProperties(OpenAiProperties.class)
public class OpenAiConfiguration {
}
