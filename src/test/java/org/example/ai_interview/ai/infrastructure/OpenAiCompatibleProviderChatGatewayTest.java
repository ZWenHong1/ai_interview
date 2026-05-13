package org.example.ai_interview.ai.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.example.ai_interview.ai.application.FollowUpGenerationContext;
import org.example.ai_interview.ai.application.InterviewPromptFactory;
import org.example.ai_interview.ai.application.ProviderRuntimeConfig;
import org.example.ai_interview.interview.model.InterviewMessageView;
import org.example.ai_interview.tenant.application.TenantRuntimeConfigService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OpenAiCompatibleProviderChatGatewayTest {

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void generateFollowUp_shouldReadReasoningContentForXiaomiMimoCompatibleEndpoints() throws Exception {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/xiaomimimo.com/v1/chat/completions", new JsonHandler("""
                {
                  "choices": [
                    {
                      "message": {
                        "reasoning_content": "请继续说明你是如何验证索引命中的？"
                      }
                    }
                  ]
                }
                """));
        server.start();

        OpenAiCompatibleProviderChatGateway gateway = new OpenAiCompatibleProviderChatGateway(
                promptFactory(),
                new ObjectMapper(),
                WebClient.builder()
        );

        String result = gateway.generateFollowUp(providerRuntimeConfig(), followUpContext());

        assertEquals("请继续说明你是如何验证索引命中的？", result);
    }

    @Test
    void streamFollowUp_shouldEmitReasoningContentDeltasForXiaomiMimoCompatibleEndpoints() throws Exception {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/xiaomimimo.com/v1/chat/completions", new SseHandler("""
                data: {"choices":[{"delta":{"reasoning_content":"第一段"}}]}

                data: {"choices":[{"delta":{"reasoning_content":"第二段"}}]}

                data: [DONE]

                """));
        server.start();

        OpenAiCompatibleProviderChatGateway gateway = new OpenAiCompatibleProviderChatGateway(
                promptFactory(),
                new ObjectMapper(),
                WebClient.builder()
        );

        List<String> chunks = gateway.streamFollowUp(providerRuntimeConfig(), followUpContext()).collectList().block();

        assertEquals(List.of("第一段", "第二段"), chunks);
    }

    private ProviderRuntimeConfig providerRuntimeConfig() {
        return new ProviderRuntimeConfig(
                "openai",
                "OpenAI",
                "mimo-secret",
                "http://127.0.0.1:" + server.getAddress().getPort() + "/xiaomimimo.com/v1",
                "mimo-v2.5",
                true,
                100,
                1,
                5,
                false,
                Map.of()
        );
    }

    private FollowUpGenerationContext followUpContext() {
        return new FollowUpGenerationContext(
                "session-001",
                "Go 后端面试",
                "Go Backend Engineer",
                "P6",
                List.of(new InterviewMessageView(
                        "msg-001",
                        "session-001",
                        1,
                        "CANDIDATE",
                        "我会先看慢查询日志。",
                        null,
                        null,
                        Instant.now()
                )),
                List.of()
        );
    }

    private InterviewPromptFactory promptFactory() {
        TenantRuntimeConfigService tenantRuntimeConfigService = Mockito.mock(TenantRuntimeConfigService.class);
        Mockito.when(tenantRuntimeConfigService.getPromptPolicy()).thenReturn(Map.of());
        return new InterviewPromptFactory(tenantRuntimeConfigService);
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

    private record SseHandler(String responseBody) implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/event-stream");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream outputStream = exchange.getResponseBody()) {
                outputStream.write(bytes);
            }
        }
    }
}
