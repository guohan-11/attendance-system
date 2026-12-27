package com.attendance.controller;

import com.attendance.entity.Emp;
import com.attendance.entity.SysUser;
import com.attendance.service.EmpService;
import com.attendance.service.SysUserService;
import com.attendance.vo.LoginVo;
import com.attendance.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {
    @Autowired
    private SysUserService userService;

    @Autowired
    private EmpService empService;

    @PostMapping("/login")
    public Result login(@RequestBody LoginVo vo) {
        SysUser user = userService.getByUsername(vo.getUsername());
        if (user != null && user.getPassword().equals(vo.getPassword())) {
            // 实际应使用密码加密比对，此处仅为演示
            Emp emp = empService.getByJobNo(user.getUsername());
            user.setJobNo(emp == null ? null : emp.getJobNo());
            user.setPassword(null);
            return Result.success(user);
        }
        return Result.error("用户名或密码错误");
    }
}
