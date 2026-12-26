package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("att_device")
public class AttDevice {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String deviceNo;
    private String deviceName;
    private Integer status;       // 0离线 1在线 2故障
    private Long bindEmpId;       // 绑定员工ID
    private Double centerLon;
    private Double centerLat;
    private Integer fenceRadius;
    private LocalDateTime createTime;
}
