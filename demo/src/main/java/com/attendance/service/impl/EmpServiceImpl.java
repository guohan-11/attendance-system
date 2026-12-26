package com.attendance.service.impl;

import com.attendance.entity.Emp;
import com.attendance.mapper.EmpMapper;
import com.attendance.service.EmpService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class EmpServiceImpl extends ServiceImpl<EmpMapper, Emp> implements EmpService {
    @Override
    public Emp getByJobNo(String jobNo) {
        // 使用 MyBatis-Plus 条件构造器
        return lambdaQuery().eq(Emp::getJobNo, jobNo).one();
    }
}
