package com.attendance.controller;

import com.attendance.entity.AttRecord;
import com.attendance.service.AttRecordService;
import com.attendance.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/record")
@CrossOrigin
public class RecordController {
    @Autowired
    private AttRecordService recordService;

    @PostMapping("/clock")
    public Result clock(@RequestBody AttRecord record) {
        record.setClockTime(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());

        // 自动判断考勤状态（示例逻辑）
        int hour = LocalDateTime.now().getHour();
        if (record.getClockType() == 1) { // 上班打卡
            if (hour <= 9) {
                record.setAttStatus(1); // 正常
            } else if (hour <= 10) {
                record.setAttStatus(2); // 迟到
            } else {
                record.setAttStatus(3); // 旷工
            }
        } else if (record.getClockType() == 2) { // 下班打卡
            if (hour >= 18) {
                record.setAttStatus(1); // 正常
            } else {
                record.setAttStatus(4); // 早退
            }
        } else {
            record.setAttStatus(1); // 外勤默认正常
        }

        return Result.success(recordService.save(record));
    }

    @GetMapping("/my")
    public Result getMyRecords(@RequestParam String jobNo) {
        // 查询该员工的所有打卡记录
        List<AttRecord> list = recordService.lambdaQuery()
                .eq(AttRecord::getJobNo, jobNo)
                .orderByDesc(AttRecord::getClockTime)
                .list();
        return Result.success(list);
    }

    @GetMapping("/all")
    public Result getAllRecords() {
        List<AttRecord> list = recordService.lambdaQuery()
                .orderByDesc(AttRecord::getClockTime)
                .list();
        return Result.success(list);
    }
}
