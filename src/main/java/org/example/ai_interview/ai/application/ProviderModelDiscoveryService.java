package org.example.ai_interview.ai.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.ai.interfaces.dto.ProviderModelFetchRequest;
import org.example.ai_interview.common.error.BusinessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Provider 模型发现服务。
 */
@Service
public class ProviderModelDiscoveryService {

    private final ObjectMapper objectMapper;
    private final WebClient.Builder webClientBuilder;

    public ProviderModelDiscoveryService(
            ObjectMapper objectMapper,
            WebClient.Builder webClientBuilder
    ) {
        this.objectMapper = objectMapper;
        this.webClientBuilder = webClientBuilder;
    }

    public Map<String, Object> fetchModels(ProviderModelFetchRequest request) {
        if (isEdgeTtsRequest(request)) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("capability", request.getCapability());
            response.put("resolvedUrl", "static://edge-tts");
            response.put("items", List.of("edge-tts"));
            return response;
        }

        String resolvedUrl = ProviderConfigSupport.resolveModelsUrl(request.getBaseUrl(), request.getModelsPath());

        WebClient.RequestHeadersSpec<?> requestSpec = webClientBuilder.build()
                .get()
                .uri(resolvedUrl);
        if (StringUtils.hasText(request.getApiKey())) {
            requestSpec.header(HttpHeaders.AUTHORIZATION, "Bearer " + request.getApiKey().trim());
            if (ProviderConfigSupport.isXiaomiMimoCompatibleUrl(request.getBaseUrl())) {
                requestSpec.header("api-key", request.getApiKey().trim());
            }
        }

        String responseBody = requestSpec
                .retrieve()
                .bodyToMono(String.class)
                .onErrorMap(exception -> new BusinessException(
                        "PROVIDER_MODEL_FETCH_FAILED",
                        "模型列表拉取失败: " + exception.getMessage(),
                        HttpStatus.BAD_GATEWAY
                ))
                .block();

        List<String> items = ProviderConfigSupport.extractModelIds(responseBody == null ? "" : responseBody, objectMapper);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("capability", request.getCapability());
        response.put("resolvedUrl", resolvedUrl);
        response.put("items", items);
        return response;
    }

    private boolean isEdgeTtsRequest(ProviderModelFetchRequest request) {
        if (request == null || !"tts".equalsIgnoreCase(request.getCapability())) {
            return false;
        }
        String format = request.getFormat();
        return "edge".equalsIgnoreCase(format)
                || "edge-tts".equalsIgnoreCase(format)
                || "libretts".equalsIgnoreCase(format);
    }
}
