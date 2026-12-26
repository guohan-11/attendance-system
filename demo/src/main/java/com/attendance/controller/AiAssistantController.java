package com.attendance.controller;

import com.attendance.service.AiAssistantService;
import com.attendance.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiAssistantController {

    @Autowired
    private AiAssistantService aiAssistantService;

    // ✅ 改为 @RequestParam，前端用 GET 请求传参
    @GetMapping("/ask")
    public Result ask(@RequestParam String question) {
        try {
            String answer = aiAssistantService.askQuestion(question);
            return Result.success(answer);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("AI 服务暂时不可用：" + e.getMessage());
        }
    }
}
