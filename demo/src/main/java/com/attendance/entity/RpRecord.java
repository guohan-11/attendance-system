package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@TableName("rp_record")
public class RpRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String empNo;
    private Integer rpType;       // 1迟到扣款 2旷工扣款 3加班奖励 4全勤奖
    private BigDecimal money;
    private LocalDate attendanceDate;
    private Integer auditStatus;  // 0待复核 1已复核
    private LocalDateTime createTime;
}
