package com.attendance.service;

import com.attendance.entity.KnowledgeDocument;
import com.attendance.mapper.KnowledgeDocumentMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ConditionalOnProperty(name = "app.ai.enabled", havingValue = "true")
public class KnowledgeQaService {

    private static final String SYSTEM_PROMPT = """
            你是一个文档问答助手。请仅根据提供的参考资料回答用户的问题；
            如果参考资料中没有相关信息，请明确说明没有找到，不要编造。
            回答末尾请标注引用的资料编号和文件名。
            """;

    private final DeepSeekClient deepSeekClient;
    private final KnowledgeDocumentMapper documentMapper;

    public KnowledgeQaService(DeepSeekClient deepSeekClient, KnowledgeDocumentMapper documentMapper) {
        this.deepSeekClient = deepSeekClient;
        this.documentMapper = documentMapper;
    }

    public String askKnowledge(String question) {
        List<KnowledgeDocument> docs = documentMapper.selectList(null);
        if (docs.isEmpty()) {
            return "暂无知识库文档，请先上传文件。";
        }

        List<KnowledgeRetriever.Chunk> chunks =
                KnowledgeRetriever.retrieve(docs, question, KnowledgeRetriever.DEFAULT_TOP_K);
        if (chunks.isEmpty()) {
            return "知识库中未找到与问题相关的资料，请尝试更换关键词，或先上传相关文档。";
        }

        StringBuilder context = new StringBuilder();
        for (int i = 0; i < chunks.size(); i++) {
            KnowledgeRetriever.Chunk chunk = chunks.get(i);
            String block = "【资料" + (i + 1) + " 来源：" + chunk.getFileName() + "】\n"
                    + chunk.getText() + "\n\n";
            if (context.length() + block.length() > 6000) {
                break;
            }
            context.append(block);
        }

        return deepSeekClient.ask(SYSTEM_PROMPT,
                "参考资料：\n" + context + "\n问题：" + question);
    }
}
