package com.attendance.service.impl;

import com.attendance.entity.RpRecord;
import com.attendance.mapper.RpRecordMapper;
import com.attendance.service.RpRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class RpRecordServiceImpl extends ServiceImpl<RpRecordMapper, RpRecord> implements RpRecordService {
}
