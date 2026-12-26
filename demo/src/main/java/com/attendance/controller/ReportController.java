package com.attendance.controller;

import com.attendance.mapper.AttRecordMapper;
import com.attendance.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
@CrossOrigin
public class ReportController {
    @Autowired
    private AttRecordMapper recordMapper;

    @GetMapping("/monthly")
    public Result getMonthlyReport(@RequestParam String jobNo, @RequestParam String month) {
        List<Map<String, Object>> result = recordMapper.selectMonthlyReportByJobNo(jobNo, month);
        return Result.success(result);
    }

    // 扩展：部门汇总等
}