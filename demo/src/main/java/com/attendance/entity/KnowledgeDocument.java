package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("knowledge_document")
public class KnowledgeDocument {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String fileId;          // 文件唯一标识（UUID）

    private String fileName;        // 原始文件名

    private Long fileSize;          // 文件大小（字节）

    private String content;         // 文档全文内容（或分块内容，此处存储完整内容）

    private Long userId;            // 上传用户ID

    private String fileType;        // 文件类型（pdf/docx/txt等）

    private LocalDateTime uploadTime; // 上传时间
}