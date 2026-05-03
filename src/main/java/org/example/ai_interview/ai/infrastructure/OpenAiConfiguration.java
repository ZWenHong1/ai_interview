package org.example.ai_interview.ai.infrastructure;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.example.ai_interview.ai.application.ProviderRoutingProperties;

/*
 * OpenAI 配置注册类。
 *
 * CTO 视角：
 * 将 AI 配置属性显式注册，避免把配置散落在业务代码中。
 */
@Configuration
@EnableConfigurationProperties({
        OpenAiProperties.class,
        OpenAiResponseProperties.class,
        DeepSeekProperties.class,
        GeminiProperties.class,
        ProviderRoutingProperties.class
})
public class OpenAiConfiguration {
}
