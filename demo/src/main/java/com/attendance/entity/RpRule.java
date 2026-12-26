package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@TableName("rp_rule")
public class RpRule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String ruleName;
    private Integer ruleType;     // 1迟到 2早退 3缺卡 4旷工 5全勤
    private BigDecimal triggerValue;
    private BigDecimal money;
    private Integer status;
    private LocalDateTime createTime;
}
