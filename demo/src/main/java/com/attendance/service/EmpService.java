package com.attendance.service;

import com.attendance.entity.Emp;
import com.baomidou.mybatisplus.extension.service.IService;

public interface EmpService extends IService<Emp> {
    // 可自定义扩展方法，例如根据工号查询
    Emp getByJobNo(String jobNo);
}
