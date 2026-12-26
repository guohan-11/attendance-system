package com.attendance.service;

import com.attendance.entity.AttRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

public interface AttRecordService extends IService<AttRecord> {
    // 自定义：根据工号查询最近打卡记录
    List<AttRecord> getRecentRecords(String jobNo, int limit);
}
