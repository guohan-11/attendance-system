package com.attendance.service;

import com.attendance.entity.AttRecord;
import com.attendance.entity.Emp;
import com.attendance.mapper.AttRecordMapper;
import com.attendance.mapper.EmpMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class AttendanceToolService {

    @Autowired
    private EmpMapper empMapper;

    @Autowired
    private AttRecordMapper attRecordMapper;

    /**
     * 查询员工信息
     */
    @Tool(description = "根据工号查询员工基本信息，返回姓名、部门、手机号等")
    public String getEmployeeInfo(
            @ToolParam(description = "员工工号，如 user01") String jobNo) {
        LambdaQueryWrapper<Emp> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Emp::getJobNo, jobNo);
        Emp emp = empMapper.selectOne(wrapper);
        if (emp == null) {
            return "未找到工号为 " + jobNo + " 的员工";
        }
        return String.format("工号：%s，姓名：%s，部门ID：%d，手机：%s，状态：%s",
                emp.getJobNo(), emp.getEmpName(), emp.getDeptId(),
                emp.getPhone(), emp.getStatus() == 1 ? "在职" : "离职");
    }

    /**
     * ✅ 修正点1：isEmpty() 括号修正
     * ✅ 修正点2：apply 方法参数修正
     */
    @Tool(description = "查询指定员工某个月的考勤记录，返回打卡统计（正常/迟到/旷工/早退/外勤）")
    public String getAttendanceRecords(
            @ToolParam(description = "员工工号，如 user01") String jobNo,
            @ToolParam(description = "月份，格式 yyyy-MM，如 2026-07") String month) {

        // 先查员工是否存在
        LambdaQueryWrapper<Emp> empWrapper = new LambdaQueryWrapper<>();
        empWrapper.eq(Emp::getJobNo, jobNo);
        Emp emp = empMapper.selectOne(empWrapper);
        if (emp == null) {
            return "未找到工号为 " + jobNo + " 的员工，请确认工号是否正确";
        }

        // ✅ 查询打卡记录（修正 isEmpty() 括号，修正 apply 语法）
        LambdaQueryWrapper<AttRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttRecord::getJobNo, jobNo)
                .apply("DATE_FORMAT(clock_time, '%Y-%m') = {0}", month)
                .orderByAsc(AttRecord::getClockTime);
        List<AttRecord> records = attRecordMapper.selectList(wrapper);

        // ✅ 修正点：isEmpty() 而不是 isEmptyO
        if (records.isEmpty()) {
            return "员工 " + jobNo + " 在 " + month + " 没有打卡记录";
        }

        // 统计汇总
        long normal = records.stream().filter(r -> r.getAttStatus() != null && r.getAttStatus() == 1
                && r.getClockType() != null && (r.getClockType() == 1 || r.getClockType() == 2)).count();
        long late = records.stream().filter(r -> r.getAttStatus() != null && r.getAttStatus() == 2).count();
        long absent = records.stream().filter(r -> r.getAttStatus() != null && r.getAttStatus() == 3).count();
        long early = records.stream().filter(r -> r.getAttStatus() != null && r.getAttStatus() == 4).count();
        long external = records.stream().filter(r -> r.getClockType() != null && r.getClockType() == 3).count();

        return String.format("%s 在 %s 共打卡 %d 次，其中正常 %d 次，迟到 %d 次，旷工 %d 次，早退 %d 次，外勤 %d 次",
                jobNo, month, records.size(), normal, late, absent, early, external);
    }

    /**
     * 修改员工手机号
     */
    @Tool(description = "修改员工手机号，需提供工号和新手机号")
    public String updateEmployeePhone(
            @ToolParam(description = "员工工号") String jobNo,
            @ToolParam(description = "新手机号") String newPhone) {

        LambdaQueryWrapper<Emp> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Emp::getJobNo, jobNo);
        Emp emp = empMapper.selectOne(wrapper);
        if (emp == null) {
            return "未找到工号为 " + jobNo + " 的员工";
        }
        emp.setPhone(newPhone);
        empMapper.updateById(emp);
        return "员工 " + jobNo + " 的手机号已更新为 " + newPhone;
    }
}
