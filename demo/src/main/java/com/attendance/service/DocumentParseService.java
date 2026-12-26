package com.attendance.service;

import com.attendance.entity.KnowledgeDocument;
import com.attendance.mapper.KnowledgeDocumentMapper;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentParseService {

    private final KnowledgeDocumentMapper documentMapper;

    // 构造器注入
    public DocumentParseService(KnowledgeDocumentMapper documentMapper) {
        this.documentMapper = documentMapper;
    }

    public int parseAndStoreDocument(MultipartFile file, Long userId) throws Exception {

        // 1. 读取文档
        TikaDocumentReader reader = new TikaDocumentReader(
                new InputStreamResource(file.getInputStream())
        );
        List<Document> documents = reader.read();
        System.out.println("📄 读取到 " + documents.size() + " 个文档");

        // 2. 合并所有文本内容（简单方式）
        String fullContent = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        // 3. 保存到数据库
        String fileId = UUID.randomUUID().toString();
        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setFileId(fileId);
        doc.setFileName(file.getOriginalFilename());
        doc.setFileSize(file.getSize());
        doc.setContent(fullContent);
        doc.setUserId(userId);
        String fileName = file.getOriginalFilename();
        if (fileName != null && fileName.contains(".")) {
            doc.setFileType(fileName.substring(fileName.lastIndexOf(".") + 1));
        }
        doc.setUploadTime(LocalDateTime.now());
        documentMapper.insert(doc);

        System.out.println("💾 文档已保存到数据库，文件ID：" + fileId);

        return 1; // 返回 1 表示上传成功
    }
}