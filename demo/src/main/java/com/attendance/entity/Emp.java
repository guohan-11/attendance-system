package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("emp")
public class Emp {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String faceDescriptor; // 存储 JSON 字符串
    private String jobNo;
    private String empName;
    private Long deptId;
    private String phone;
    private String faceUrl;
    private Integer status;
    private LocalDateTime createTime;
}
