package com.attendance.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "spring.ai.dashscope.enabled", havingValue = "true")
public class AiAssistantService {

    private final ChatClient chatClient;

    // ✅ 构造函数增加 SearchService 参数，并注册到 defaultTools
    public AiAssistantService(ChatClient.Builder builder,
                              AttendanceToolService toolService,
                              SearchService searchService) {
        this.chatClient = builder
                .defaultSystem("你是一个考勤系统助手，可以帮助用户查询和修改考勤数据。" +
                        "当用户询问数据时，请优先使用提供的工具获取真实数据。" +
                        "修改数据前请向用户确认。" +
                        "如果用户询问实时信息（如天气、新闻、最新事件），请使用搜索工具。")
                .defaultTools(toolService, searchService)  // ✅ 注册两个工具
                .build();
    }

    public String askQuestion(String userMessage) {
        return chatClient.prompt()
                .user(userMessage)
                .call()
                .content();
    }
}
