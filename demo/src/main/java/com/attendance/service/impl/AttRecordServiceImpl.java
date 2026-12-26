package com.attendance.service.impl;

import com.attendance.entity.AttRecord;
import com.attendance.mapper.AttRecordMapper;
import com.attendance.service.AttRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AttRecordServiceImpl extends ServiceImpl<AttRecordMapper, AttRecord> implements AttRecordService {
    @Override
    public List<AttRecord> getRecentRecords(String jobNo, int limit) {
        return lambdaQuery()
                .eq(AttRecord::getJobNo, jobNo)
                .orderByDesc(AttRecord::getClockTime)
                .last("limit " + limit)
                .list();
    }
}
