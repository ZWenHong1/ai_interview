package org.example.ai_interview.ai.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.common.error.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Provider 配置辅助工具。
 */
public final class ProviderConfigSupport {

    private ProviderConfigSupport() {
    }

    public static Map<String, Object> parseConfigMap(String configJson, ObjectMapper objectMapper) {
        if (!StringUtils.hasText(configJson)) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(configJson, new TypeReference<LinkedHashMap<String, Object>>() {
            });
        } catch (Exception exception) {
            throw new BusinessException("PROVIDER_CONFIG_INVALID", "Provider 配置 JSON 非法: " + exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> readSection(Map<String, Object> configMap, String section) {
        if (configMap == null || configMap.isEmpty() || !StringUtils.hasText(section)) {
            return Map.of();
        }
        Object value = configMap.get(section);
        if (value instanceof Map<?, ?> nestedMap) {
            return (Map<String, Object>) nestedMap;
        }
        return Map.of();
    }

    public static String readString(Map<String, Object> configMap, String key, String defaultValue) {
        if (configMap == null || configMap.isEmpty() || !StringUtils.hasText(key)) {
            return defaultValue;
        }
        Object value = configMap.get(key);
        if (value == null) {
            return defaultValue;
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? defaultValue : text;
    }

    public static String readSectionString(Map<String, Object> configMap, String section, String key, String defaultValue) {
        return readString(readSection(configMap, section), key, defaultValue);
    }

    public static String resolveModelsUrl(String baseUrl, String modelsPath) {
        String normalizedBaseUrl = normalizeBaseUrl(baseUrl);
        String normalizedModelsPath = StringUtils.hasText(modelsPath) ? modelsPath.trim() : "/models";
        if (!normalizedModelsPath.startsWith("/")) {
            normalizedModelsPath = "/" + normalizedModelsPath;
        }
        return normalizedBaseUrl + normalizedModelsPath;
    }

    public static String resolveChatCompletionsUrl(String baseUrl) {
        String normalizedBaseUrl = normalizeBaseUrl(baseUrl);
        if (normalizedBaseUrl.endsWith("/chat/completions")) {
            return normalizedBaseUrl;
        }
        return normalizedBaseUrl + "/chat/completions";
    }

    public static boolean isXiaomiMimoCompatibleUrl(String baseUrl) {
        if (!StringUtils.hasText(baseUrl)) {
            return false;
        }
        return normalizeBaseUrl(baseUrl).toLowerCase().contains("xiaomimimo.com");
    }

    public static List<String> extractModelIds(String responseBody, ObjectMapper objectMapper) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<String> modelIds = new ArrayList<>();

            JsonNode dataNode = root.path("data");
            if (dataNode.isArray()) {
                for (JsonNode item : dataNode) {
                    String id = item.path("id").asText("");
                    if (!id.isBlank()) {
                        modelIds.add(id);
                    }
                }
            }

            JsonNode modelsNode = root.path("models");
            if (modelsNode.isArray()) {
                for (JsonNode item : modelsNode) {
                    String name = item.path("name").asText("");
                    if (name.startsWith("models/")) {
                        name = name.substring("models/".length());
                    }
                    if (!name.isBlank()) {
                        modelIds.add(name);
                    }
                }
            }

            return modelIds.stream().distinct().sorted().toList();
        } catch (Exception exception) {
            throw new BusinessException("PROVIDER_MODEL_PARSE_FAILED", "模型列表解析失败: " + exception.getMessage(), HttpStatus.BAD_GATEWAY);
        }
    }

    private static String normalizeBaseUrl(String baseUrl) {
        if (!StringUtils.hasText(baseUrl)) {
            return "";
        }
        String normalized = baseUrl.trim();
        if (normalized.endsWith("/chat/completions")) {
            normalized = normalized.substring(0, normalized.length() - "/chat/completions".length());
        }
        if (normalized.endsWith("/audio/speech")) {
            normalized = normalized.substring(0, normalized.length() - "/audio/speech".length());
        }
        if (normalized.endsWith("/audio/transcriptions")) {
            normalized = normalized.substring(0, normalized.length() - "/audio/transcriptions".length());
        }
        return normalized.endsWith("/") ? normalized.substring(0, normalized.length() - 1) : normalized;
    }
}
