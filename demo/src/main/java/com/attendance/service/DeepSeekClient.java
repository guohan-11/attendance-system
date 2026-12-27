package com.attendance.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * DeepSeek 的 OpenAI 兼容 Chat Completions 客户端。
 * 支持普通对话和一次或多次工具调用，不依赖 OpenAI SDK。
 */
@Service
@ConditionalOnProperty(name = "app.ai.enabled", havingValue = "true")
public class DeepSeekClient {

    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final Duration timeout;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public DeepSeekClient(@Value("${app.ai.base-url:https://api.deepseek.com}") String baseUrl,
                          @Value("${app.ai.api-key:}") String apiKey,
                          @Value("${app.ai.model:deepseek-chat}") String model,
                          @Value("${app.ai.timeout-seconds:60}") long timeoutSeconds) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("DEEPSEEK_API_KEY 未配置，无法启用 AI 功能");
        }
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.apiKey = apiKey;
        this.model = model;
        this.timeout = Duration.ofSeconds(timeoutSeconds);
    }

    /** 普通对话，不需要工具。 */
    public String ask(String systemPrompt, String userPrompt) {
        return chat(systemPrompt, userPrompt, List.of(), Map.of());
    }

    /** 带工具调用的对话，最多执行 5 轮工具调用。 */
    public String chat(String systemPrompt, String userPrompt,
                       List<Map<String, Object>> tools,
                       Map<String, Function<Map<String, Object>, String>> toolHandlers) {
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(message("system", systemPrompt));
        messages.add(message("user", userPrompt));

        for (int round = 0; round < 5; round++) {
            Map<String, Object> request = new LinkedHashMap<>();
            request.put("model", model);
            request.put("messages", messages);
            request.put("stream", false);
            if (tools != null && !tools.isEmpty()) {
                request.put("tools", tools);
                request.put("tool_choice", "auto");
            }

            JsonNode root = post(request);
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.isEmpty()) {
                throw new IllegalStateException("AI 返回格式异常：" + root);
            }
            JsonNode reply = choices.get(0).path("message");
            JsonNode toolCalls = reply.path("tool_calls");
            if (!toolCalls.isArray() || toolCalls.isEmpty()) {
                return reply.path("content").asText("");
            }

            Map<String, Object> assistantMessage = new LinkedHashMap<>();
            assistantMessage.put("role", "assistant");
            assistanceContent(assistantMessage, reply);
            assistantMessage.put("tool_calls", objectMapper.convertValue(toolCalls, List.class));
            messages.add(assistantMessage);

            for (JsonNode call : toolCalls) {
                String callId = call.path("id").asText();
                String name = call.path("function").path("name").asText();
                String arguments = call.path("function").path("arguments").asText("{}");
                Map<String, Object> args;
                try {
                    args = arguments.isBlank()
                            ? Map.of()
                            : objectMapper.readValue(arguments, new TypeReference<Map<String, Object>>() {});
                } catch (Exception e) {
                    args = Map.of();
                }

                String result;
                try {
                    Function<Map<String, Object>, String> handler = toolHandlers.get(name);
                    result = handler == null ? "未知工具：" + name : handler.apply(args);
                } catch (Exception e) {
                    result = "工具执行失败：" + e.getMessage();
                }

                Map<String, Object> toolMessage = new LinkedHashMap<>();
                toolMessage.put("role", "tool");
                toolMessage.put("tool_call_id", callId);
                toolMessage.put("content", result);
                messages.add(toolMessage);
            }
        }
        throw new IllegalStateException("AI 工具调用次数过多，请简化问题后重试");
    }

    private static void assistanceContent(Map<String, Object> assistantMessage, JsonNode reply) {
        JsonNode content = reply.path("content");
        assistantMessage.put("content", content.isMissingNode() || content.isNull() ? null : content.asText());
    }

    private static Map<String, Object> message(String role, String content) {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }

    private JsonNode post(Map<String, Object> payload) {
        try {
            String body = objectMapper.writeValueAsString(payload);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/chat/completions"))
                    .timeout(timeout)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String errorBody = response.body();
                if (errorBody.length() > 500) {
                    errorBody = errorBody.substring(0, 500);
                }
                throw new IllegalStateException("DeepSeek API 调用失败（HTTP "
                        + response.statusCode() + "）：" + errorBody);
            }
            JsonNode root = objectMapper.readTree(response.body());
            if (root.hasNonNull("error")) {
                throw new IllegalStateException("DeepSeek API 错误："
                        + root.path("error").path("message").asText());
            }
            return root;
        } catch (IOException e) {
            throw new IllegalStateException("DeepSeek API 请求失败：" + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("DeepSeek API 请求被中断", e);
        }
    }
}
