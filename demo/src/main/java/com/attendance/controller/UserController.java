package com.attendance.controller;

import com.attendance.entity.Emp;
import com.attendance.service.EmpService;
import com.attendance.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/emp")
@CrossOrigin
public class UserController {
    @Autowired
    private EmpService empService;

    @GetMapping("/list")
    public Result list() {
        return Result.success(empService.list());
    }

    @PostMapping("/add")
    public Result add(@RequestBody Emp emp) {
        return Result.success(empService.save(emp));
    }

    @PutMapping("/update")
    public Result update(@RequestBody Emp emp) {
        return Result.success(empService.updateById(emp));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        return Result.success(empService.removeById(id));
    }
}
