package com.attendance.service.impl;

import com.attendance.entity.AttDevice;
import com.attendance.mapper.AttDeviceMapper;
import com.attendance.service.AttDeviceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class AttDeviceServiceImpl extends ServiceImpl<AttDeviceMapper, AttDevice> implements AttDeviceService {
}
