package com.attendance.controller;

import com.attendance.entity.RpRule;
import com.attendance.service.RpRuleService;
import com.attendance.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/rule")
@CrossOrigin
public class RuleController {
    @Autowired
    private RpRuleService ruleService;

    @GetMapping("/list")
    public Result list() {
        return Result.success(ruleService.list());
    }

    @PostMapping("/add")
    public Result add(@RequestBody RpRule rule) {
        return Result.success(ruleService.save(rule));
    }

    @PutMapping("/update")
    public Result update(@RequestBody RpRule rule) {
        return Result.success(ruleService.updateById(rule));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        return Result.success(ruleService.removeById(id));
    }
}
