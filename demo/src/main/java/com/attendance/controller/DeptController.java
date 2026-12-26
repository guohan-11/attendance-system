package com.attendance.controller;

import com.attendance.entity.SysDept;
import com.attendance.service.SysDeptService;
import com.attendance.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dept")
@CrossOrigin
public class DeptController {
    @Autowired
    private SysDeptService deptService;

    @GetMapping("/list")
    public Result list() {
        return Result.success(deptService.list());
    }

    @PostMapping("/add")
    public Result add(@RequestBody SysDept dept) {
        return Result.success(deptService.save(dept));
    }

    @PutMapping("/update")
    public Result update(@RequestBody SysDept dept) {
        return Result.success(deptService.updateById(dept));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        return Result.success(deptService.removeById(id));
    }
}