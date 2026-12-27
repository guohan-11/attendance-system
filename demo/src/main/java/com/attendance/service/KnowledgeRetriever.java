package com.attendance.service;

import com.attendance.entity.KnowledgeDocument;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 轻量文档检索：按段落/句子分块，使用关键词重叠度排序取 Top-K。
 * 不依赖向量数据库或外部服务，便于本地演示和单元测试。
 */
public final class KnowledgeRetriever {

    public static final int DEFAULT_CHUNK_SIZE = 500;
    public static final int DEFAULT_OVERLAP = 50;
    public static final int DEFAULT_TOP_K = 3;

    private static final Set<String> STOP_TERMS = Set.of(
            "怎么", "什么", "这个", "那个", "一下", "请问", "如何", "可以",
            "是否", "哪些", "多少", "为什么", "讲了", "介绍了", "的是", "是什"
    );

    private static final Set<String> SUMMARY_HINTS = Set.of(
            "总结", "概括", "讲了什么", "主要内容", "全文", "介绍一下"
    );

    private static final Pattern TOKEN_PATTERN =
            Pattern.compile("[a-z0-9]{2,}|[\\u4e00-\\u9fff]+");

    private KnowledgeRetriever() {
    }

    public static List<Chunk> retrieve(List<KnowledgeDocument> docs, String question, int topK) {
        if (docs == null || docs.isEmpty() || question == null || question.isBlank() || topK <= 0) {
            return List.of();
        }

        Set<String> terms = tokenize(question);
        boolean summaryQuery = SUMMARY_HINTS.stream().anyMatch(question::contains);

        List<ScoredChunk> scored = new ArrayList<>();
        int order = 0;
        for (KnowledgeDocument doc : docs) {
            if (doc == null || doc.getContent() == null || doc.getContent().isBlank()) {
                continue;
            }
            int index = 0;
            for (String text : splitText(doc.getContent(), DEFAULT_CHUNK_SIZE, DEFAULT_OVERLAP)) {
                if (text.isBlank()) {
                    continue;
                }
                int score = score(text, terms);
                scored.add(new ScoredChunk(doc.getFileName(), index++, text, score, order++));
            }
        }

        if (scored.isEmpty()) {
            return List.of();
        }

        List<ScoredChunk> ranked = scored.stream()
                .filter(c -> c.score > 0)
                .sorted(Comparator.comparingInt((ScoredChunk c) -> c.score).reversed()
                        .thenComparingInt(c -> c.order))
                .toList();

        if (ranked.isEmpty() && summaryQuery) {
            ranked = scored.stream()
                    .sorted(Comparator.comparingInt((ScoredChunk c) -> c.order))
                    .toList();
        }

        return ranked.stream()
                .limit(topK)
                .map(c -> new Chunk(c.fileName, c.index, c.text, c.score))
                .toList();
    }

    public static List<String> splitText(String text, int maxChars, int overlap) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n').trim();
        int size = Math.max(50, maxChars);
        int overlapSize = Math.max(0, Math.min(overlap, size / 2));

        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(normalized.length(), start + size);
            if (end < normalized.length()) {
                int boundary = lastBoundary(normalized, start + size / 2, end);
                if (boundary > start) {
                    end = boundary;
                }
            }
            String chunk = normalized.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }
            if (end >= normalized.length()) {
                break;
            }
            start = Math.max(start + 1, end - overlapSize);
        }
        return chunks;
    }

    private static int lastBoundary(String text, int from, int end) {
        for (int i = end - 1; i >= from; i--) {
            char c = text.charAt(i);
            if (c == '。' || c == '！' || c == '？' || c == '!' || c == '?'
                    || c == '；' || c == ';' || c == '.' || c == '\n') {
                return i + 1;
            }
        }
        return -1;
    }

    private static int score(String text, Set<String> terms) {
        if (terms.isEmpty()) {
            return 0;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        int score = 0;
        for (String term : terms) {
            int count = 0;
            int from = 0;
            while (count < 3) {
                int pos = lower.indexOf(term, from);
                if (pos < 0) {
                    break;
                }
                count++;
                from = pos + term.length();
            }
            score += count;
        }
        return score;
    }

    private static Set<String> tokenize(String question) {
        Set<String> terms = new LinkedHashSet<>();
        String lower = question.toLowerCase(Locale.ROOT);
        Matcher matcher = TOKEN_PATTERN.matcher(lower);
        while (matcher.find()) {
            String token = matcher.group();
            if (token.charAt(0) >= 'a' && token.charAt(0) <= 'z'
                    || Character.isDigit(token.charAt(0))) {
                if (!STOP_TERMS.contains(token)) {
                    terms.add(token);
                }
                continue;
            }
            if (token.length() == 1) {
                terms.add(token);
                continue;
            }
            for (int i = 0; i < token.length() - 1; i++) {
                String bigram = token.substring(i, i + 2);
                if (!STOP_TERMS.contains(bigram)) {
                    terms.add(bigram);
                }
            }
        }
        return terms;
    }

    private static final class ScoredChunk {
        private final String fileName;
        private final int index;
        private final String text;
        private final int score;
        private final int order;

        private ScoredChunk(String fileName, int index, String text, int score, int order) {
            this.fileName = fileName;
            this.index = index;
            this.text = text;
            this.score = score;
            this.order = order;
        }
    }

    public static final class Chunk {
        private final String fileName;
        private final int index;
        private final String text;
        private final int score;

        public Chunk(String fileName, int index, String text, int score) {
            this.fileName = fileName;
            this.index = index;
            this.text = text;
            this.score = score;
        }

        public String getFileName() {
            return fileName;
        }

        public int getIndex() {
            return index;
        }

        public String getText() {
            return text;
        }

        public int getScore() {
            return score;
        }
    }
}
