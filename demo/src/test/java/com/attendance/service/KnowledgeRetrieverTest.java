package com.attendance.service;

import com.attendance.entity.KnowledgeDocument;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnowledgeRetrieverTest {

    @Test
    void splitTextCreatesBoundedChunksWithOverlap() {
        String text = "第一条规定内容。".repeat(60);

        List<String> chunks = KnowledgeRetriever.splitText(text, 100, 20);

        assertTrue(chunks.size() > 1);
        assertTrue(chunks.stream().allMatch(c -> c.length() <= 100));
        assertFalse(chunks.get(0).isBlank());
    }

    @Test
    void retrieveReturnsMostRelevantChunkFirst() {
        KnowledgeDocument rules = doc("规则.md",
                "迟到超过10分钟扣款10元。迟到超过30分钟扣款30元。");
        KnowledgeDocument reward = doc("奖励.md",
                "全月无迟到早退记录，发放全勤奖200元。");

        List<KnowledgeRetriever.Chunk> chunks =
                KnowledgeRetriever.retrieve(List.of(rules, reward), "迟到怎么扣款？", 1);

        assertEquals(1, chunks.size());
        assertEquals("规则.md", chunks.get(0).getFileName());
        assertTrue(chunks.get(0).getText().contains("迟到超过10分钟"));
    }

    @Test
    void retrieveSupportsSummaryQuestions() {
        KnowledgeDocument first = doc("第一份.md", "员工入职需要提交身份证复印件。");
        KnowledgeDocument second = doc("第二份.md", "设备管理规定：设备借出需登记。");

        List<KnowledgeRetriever.Chunk> chunks =
                KnowledgeRetriever.retrieve(List.of(first, second), "请总结这些文档的主要内容", 2);

        assertEquals(2, chunks.size());
        assertEquals("第一份.md", chunks.get(0).getFileName());
        assertEquals("第二份.md", chunks.get(1).getFileName());
    }

    @Test
    void retrieveReturnsEmptyWhenNothingMatches() {
        KnowledgeDocument rules = doc("规则.md", "迟到超过10分钟扣款10元。");

        List<KnowledgeRetriever.Chunk> chunks =
                KnowledgeRetriever.retrieve(List.of(rules), "报销流程是什么？", 3);

        assertTrue(chunks.isEmpty());
    }

    @Test
    void retrieveHandlesEmptyInput() {
        assertTrue(KnowledgeRetriever.retrieve(List.of(), "任意问题", 3).isEmpty());
        assertTrue(KnowledgeRetriever.splitText("", 100, 20).isEmpty());
    }

    private KnowledgeDocument doc(String fileName, String content) {
        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setFileName(fileName);
        doc.setContent(content);
        return doc;
    }
}
