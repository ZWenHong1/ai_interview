package org.example.ai_interview.speech.asr;

import org.example.ai_interview.common.error.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.Map;

/*
 * OpenAI ASR 网关实现。
 *
 * CTO 视角：
 * 当前使用 OpenAI Whisper API，后续可扩展为多供应商路由。
 */
@Component
public class OpenAiAsrGateway implements AsrGateway {

    private final WebClient webClient;
    private final String apiKey;

    public OpenAiAsrGateway(
            WebClient.Builder webClientBuilder,
            @Value("${app.ai.openai.api-key:}") String apiKey,
            @Value("${app.ai.openai.base-url:https://api.openai.com/v1}") String baseUrl
    ) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    @Override
    public Flux<String> recognize(Flux<byte[]> audioStream, String language) {
        return audioStream.collectList()
                .flatMapMany(bytes -> {
                    byte[] audioData = bytes.stream()
                            .reduce(new byte[0], (a, b) -> {
                                byte[] result = new byte[a.length + b.length];
                                System.arraycopy(a, 0, result, 0, a.length);
                                System.arraycopy(b, 0, result, a.length, b.length);
                                return result;
                            });
                    return Flux.just(recognizeSync(audioData, language));
                });
    }

    @Override
    public String recognizeSync(byte[] audioData, String language) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new BusinessException("ASR_PROVIDER_UNAVAILABLE", "缺少 OPENAI_API_KEY，无法调用 ASR 服务", HttpStatus.SERVICE_UNAVAILABLE);
        }

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource(audioData) {
            @Override
            public String getFilename() {
                return "audio.wav";
            }
        });
        builder.part("model", "whisper-1");
        if (language != null) {
            builder.part("language", language);
        }

        Map<String, Object> response = webClient.post()
                .uri("/audio/transcriptions")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null || !response.containsKey("text")) {
            throw new BusinessException("ASR_PROVIDER_UNAVAILABLE", "ASR 识别失败", HttpStatus.SERVICE_UNAVAILABLE);
        }

        return String.valueOf(response.get("text"));
    }
}
