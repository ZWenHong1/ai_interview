package org.example.ai_interview.ai.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.example.ai_interview.ai.interfaces.dto.ProviderModelFetchRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProviderModelDiscoveryServiceTest {

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void fetchModels_shouldReturnOpenAiCompatibleModelIds() throws Exception {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/v1/models", new JsonHandler("""
                {
                  "data": [
                    { "id": "gpt-4.1-mini" },
                    { "id": "gpt-4o-mini-transcribe" },
                    { "id": "tts-1" }
                  ]
                }
                """));
        server.start();

        ProviderModelDiscoveryService service = new ProviderModelDiscoveryService(new ObjectMapper(), WebClient.builder());

        ProviderModelFetchRequest request = new ProviderModelFetchRequest();
        request.setCapability("chat");
        request.setBaseUrl("http://127.0.0.1:" + server.getAddress().getPort() + "/v1/chat/completions");
        request.setModelsPath("/models");

        Map<String, Object> result = service.fetchModels(request);

        assertEquals(List.of("gpt-4.1-mini", "gpt-4o-mini-transcribe", "tts-1"), result.get("items"));
        assertEquals("http://127.0.0.1:" + server.getAddress().getPort() + "/v1/models", result.get("resolvedUrl"));
    }

    @Test
    void fetchModels_shouldReturnStaticEdgeTtsModelWithoutCallingRemoteModelsEndpoint() {
        ProviderModelDiscoveryService service = new ProviderModelDiscoveryService(new ObjectMapper(), WebClient.builder());

        ProviderModelFetchRequest request = new ProviderModelFetchRequest();
        request.setCapability("tts");
        request.setBaseUrl("https://libretts.is-an.org");
        request.setModelsPath("/models");
        request.setFormat("edge");

        Map<String, Object> result = service.fetchModels(request);

        assertEquals(List.of("edge-tts"), result.get("items"));
        assertEquals("static://edge-tts", result.get("resolvedUrl"));
    }

    @Test
    void fetchModels_shouldSendApiKeyHeaderForXiaomiMimoCompatibleEndpoints() throws Exception {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        AtomicReference<String> apiKeyHeader = new AtomicReference<>();
        AtomicReference<String> authorizationHeader = new AtomicReference<>();
        server.createContext("/xiaomimimo.com/v1/models", exchange -> {
            apiKeyHeader.set(exchange.getRequestHeaders().getFirst("api-key"));
            authorizationHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] bytes = """
                    {
                      "data": [
                        { "id": "mimo-v2.5" }
                      ]
                    }
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream outputStream = exchange.getResponseBody()) {
                outputStream.write(bytes);
            }
        });
        server.start();

        ProviderModelDiscoveryService service = new ProviderModelDiscoveryService(new ObjectMapper(), WebClient.builder());

        ProviderModelFetchRequest request = new ProviderModelFetchRequest();
        request.setCapability("chat");
        request.setBaseUrl("http://127.0.0.1:" + server.getAddress().getPort() + "/xiaomimimo.com/v1");
        request.setModelsPath("/models");
        request.setApiKey("mimo-secret");

        Map<String, Object> result = service.fetchModels(request);

        assertEquals(List.of("mimo-v2.5"), result.get("items"));
        assertEquals("mimo-secret", apiKeyHeader.get());
        assertEquals("Bearer mimo-secret", authorizationHeader.get());
    }

    private record JsonHandler(String responseBody) implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream outputStream = exchange.getResponseBody()) {
                outputStream.write(bytes);
            }
        }
    }
}
