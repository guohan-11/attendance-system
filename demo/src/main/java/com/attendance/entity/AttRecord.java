package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("att_record")
public class AttRecord {
    @TableId(type = IdType.AUTO)
    private Long recordId;
    private String jobNo;
    private LocalDateTime clockTime;
    private Integer clockType;    // 1上班 2下班 3外勤
    private Double longitude;
    private Double latitude;
    private String address;
    private String faceUrl;
    private Integer attStatus;    // 1正常 2迟到 3旷工 4早退
    private LocalDateTime createTime;
}
