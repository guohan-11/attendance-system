package com.attendance.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
@ConditionalOnProperty(name = "app.ai.enabled", havingValue = "true")
public class AiAssistantService {

    private static final String SYSTEM_PROMPT = """
            你是一个考勤系统助手，可以帮助用户查询员工信息和考勤记录。
            当用户询问员工信息或考勤数据时，必须先调用提供的工具获取真实数据，不要编造。
            查询考勤时如果用户没有指定月份，默认查询当前月份。
            回答要简洁、清晰，使用中文。
            """;

    private final DeepSeekClient deepSeekClient;
    private final List<Map<String, Object>> tools = new ArrayList<>();
    private final Map<String, Function<Map<String, Object>, String>> handlers = new HashMap<>();

    public AiAssistantService(DeepSeekClient deepSeekClient,
                              AttendanceToolService toolService,
                              SearchService searchService,
                              @Value("${search.api.key:}") String searchApiKey) {
        this.deepSeekClient = deepSeekClient;

        registerTool("getEmployeeInfo",
                "根据工号查询员工的基本信息，包括姓名、部门、手机号和在职状态",
                Map.of("jobNo", property("string", "员工工号，例如 S001")),
                List.of("jobNo"),
                args -> toolService.getEmployeeInfo(text(args, "jobNo")));

        registerTool("getAttendanceRecords",
                "查询某个员工某个月的考勤统计，包括打卡次数、正常、迟到、旷工和早退次数",
                Map.of(
                        "jobNo", property("string", "员工工号，例如 S001"),
                        "month", property("string", "月份，格式 yyyy-MM；不填则查询当前月份")),
                List.of("jobNo"),
                args -> {
                    String month = text(args, "month");
                    if (month.isBlank()) {
                        month = YearMonth.now().toString();
                    }
                    return toolService.getAttendanceRecords(text(args, "jobNo"), month);
                });

        if (searchApiKey != null && !searchApiKey.isBlank()) {
            registerTool("webSearch",
                    "通过互联网搜索实时信息，例如天气、新闻、最新事件",
                    Map.of("query", property("string", "搜索关键词")),
                    List.of("query"),
                    args -> searchService.webSearch(text(args, "query")));
        }
    }

    public String askQuestion(String userMessage) {
        return deepSeekClient.chat(SYSTEM_PROMPT, userMessage, tools, handlers);
    }

    private void registerTool(String name, String description,
                              Map<String, Object> properties, List<String> required,
                              Function<Map<String, Object>, String> executor) {
        Map<String, Object> function = new LinkedHashMap<>();
        function.put("name", name);
        function.put("description", description);
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("type", "object");
        parameters.put("properties", properties);
        parameters.put("required", required);
        function.put("parameters", parameters);

        Map<String, Object> tool = new LinkedHashMap<>();
        tool.put("type", "function");
        tool.put("function", function);
        tools.add(tool);
        handlers.put(name, executor);
    }

    private static Map<String, Object> property(String type, String description) {
        Map<String, Object> property = new LinkedHashMap<>();
        property.put("type", type);
        property.put("description", description);
        return property;
    }

    private static String text(Map<String, Object> args, String key) {
        Object value = args.get(key);
        return value == null ? "" : String.valueOf(value).trim();
    }
}
