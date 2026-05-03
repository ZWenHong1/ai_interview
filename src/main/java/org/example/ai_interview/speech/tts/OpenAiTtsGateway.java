package org.example.ai_interview.speech.tts;

import org.example.ai_interview.common.error.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.Map;

/*
 * OpenAI TTS 网关实现。
 *
 * CTO 视角：
 * 当前使用 OpenAI TTS API，后续可扩展为多供应商路由。
 */
@Component
public class OpenAiTtsGateway implements TtsGateway {

    private final WebClient webClient;
    private final String apiKey;

    public OpenAiTtsGateway(
            WebClient.Builder webClientBuilder,
            @Value("${app.ai.openai.api-key:}") String apiKey,
            @Value("${app.ai.openai.base-url:https://api.openai.com/v1}") String baseUrl
    ) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    @Override
    public Flux<byte[]> synthesize(String text, String voiceId) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new BusinessException("TTS_PROVIDER_UNAVAILABLE", "缺少 OPENAI_API_KEY，无法调用 TTS 服务", HttpStatus.SERVICE_UNAVAILABLE);
        }

        Map<String, Object> body = Map.of(
                "model", "tts-1",
                "input", text,
                "voice", voiceId != null ? voiceId : "alloy",
                "response_format", "mp3"
        );

        return webClient.post()
                .uri("/audio/speech")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToFlux(byte[].class)
                .onErrorMap(e -> !(e instanceof BusinessException),
                        e -> new BusinessException("TTS_PROVIDER_UNAVAILABLE", "TTS 合成失败: " + e.getMessage(), HttpStatus.SERVICE_UNAVAILABLE));
    }

    @Override
    public Flux<byte[]> synthesizeWithSsml(String ssml, String voiceId) {
        return synthesize(ssml, voiceId);
    }
}
