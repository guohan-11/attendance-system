package com.attendance.service;

import com.attendance.entity.KnowledgeDocument;
import com.attendance.mapper.KnowledgeDocumentMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ConditionalOnProperty(name = "spring.ai.dashscope.enabled", havingValue = "true")
public class KnowledgeQaService {

    private final ChatClient chatClient;
    private final KnowledgeDocumentMapper documentMapper;

    // 构造器注入
    public KnowledgeQaService(ChatClient chatClient, KnowledgeDocumentMapper documentMapper) {
        this.chatClient = chatClient;
        this.documentMapper = documentMapper;
    }

    public String askKnowledge(String question) {
        // 1. 从数据库查询所有文档内容
        List<KnowledgeDocument> docs = documentMapper.selectList(null);
        if (docs.isEmpty()) {
            return "暂无知识库文档，请先上传文件。";
        }

        // 2. 拼接文档内容
        StringBuilder context = new StringBuilder();
        for (KnowledgeDocument doc : docs) {
            context.append("文件：").append(doc.getFileName()).append("\n");
            context.append(doc.getContent()).append("\n\n");
            // 限制长度
            if (context.length() > 8000) {
                context.append("（内容过长，已截断）");
                break;
            }
        }

        // 3. 调用 AI
        return chatClient.prompt()
                .system("你是一个知识库助手。请根据以下参考资料回答用户的问题。如果参考资料中没有相关信息，请明确告知用户。")
                .user("参考资料：\n" + context.toString() + "\n\n问题：" + question)
                .call()
                .content();
    }
}
