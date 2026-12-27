package com.attendance.controller;

import com.attendance.service.DocumentParseService;
import com.attendance.service.KnowledgeQaService;
import com.attendance.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/knowledge")
@CrossOrigin
public class KnowledgeController {

    @Autowired
    private DocumentParseService documentParseService;

    @Autowired(required = false)
    private KnowledgeQaService knowledgeQaService;

    /**
     * 上传文档到知识库
     */
    @PostMapping("/upload")
    public Result uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "userId", required = false) Long userId) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }
            String fileName = file.getOriginalFilename();
            if (!isSupportedFileType(fileName)) {
                return Result.error("不支持的文件格式，请上传 PDF、DOCX、XLSX、TXT、MD 等");
            }
            int chunkCount = documentParseService.parseAndStoreDocument(file, userId);
            return Result.success("上传成功，已生成 " + chunkCount + " 个知识块");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("文档解析失败：" + e.getMessage());
        }
    }

    /**
     * 知识库问答
     */
    @GetMapping("/ask")
    public Result askKnowledge(@RequestParam String question) {
        if (knowledgeQaService == null) {
            return Result.error("知识库问答未启用，请在 demo/.env 中配置 DASHSCOPE_API_KEY 并将 DASHSCOPE_ENABLED 设为 true");
        }
        try {
            String answer = knowledgeQaService.askKnowledge(question);
            return Result.success(answer);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("问答失败：" + e.getMessage());
        }
    }

    /**
     * 检查文件类型是否支持
     */
    private boolean isSupportedFileType(String fileName) {
        if (fileName == null) return false;
        String ext = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        return ext.matches("pdf|docx|xlsx|pptx|txt|md|json|html|xml");
    }
}
