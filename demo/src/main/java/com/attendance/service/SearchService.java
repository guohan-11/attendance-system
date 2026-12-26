package com.attendance.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


@Service
public class SearchService {

    @Value("${search.api.key:}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    @Tool(description = "通过互联网搜索实时信息...")
    public String webSearch(@ToolParam(description = "搜索关键词") String query) {
        String url = "https://api.bocha.cn/v1/web-search";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);
        headers.set("Content-Type", "application/json");
        String body = String.format("{\"query\": \"%s\", \"count\": 5}", query);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        try {
            RestTemplate restTemplate = new RestTemplate();
            var response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            String rawResponse = response.getBody();
            System.out.println("🔍 原始响应：" + rawResponse);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(rawResponse);
            int code = root.path("code").asInt();

            if (code != 200) {
                String msg = root.path("msg").asText("未知错误");
                return "搜索失败：" + msg;
            }

            JsonNode data = root.path("data");

            // ✅ 方式1：尝试从 data.webPages.value 取结果
            JsonNode webPages = data.path("webPages");
            JsonNode items = webPages.path("value");  // 博查返回 value 数组

            StringBuilder result = new StringBuilder();
            result.append("关于 '").append(query).append("' 的搜索结果：\n\n");

            if (items.isArray() && items.size() > 0) {
                int count = 0;
                for (JsonNode item : items) {
                    if (count >= 5) break;
                    String title = item.path("name").asText("无标题");
                    String link = item.path("url").asText("#");
                    String snippet = item.path("snippet").asText("无摘要");
                    result.append("📌 ").append(title).append("\n");
                    result.append("🔗 ").append(link).append("\n");
                    result.append("📝 ").append(snippet).append("\n");
                    result.append("---\n");
                    count++;
                }
            } else {
                // ✅ 如果没有结果，返回友好提示
                String originalQuery = data.path("queryContext").path("originalQuery").asText(query);
                result.append("没有找到关于 '").append(originalQuery).append("' 的搜索信息。\n");
                result.append("建议：\n");
                result.append("1. 尝试更具体的关键词，如 '天津天气 2026-07-14'\n");
                result.append("2. 检查博查 API 是否有免费额度限制\n");
                result.append("3. 确认搜索服务已开通\n");
            }

            return result.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "搜索失败：" + e.getMessage();
        }
    }
}
