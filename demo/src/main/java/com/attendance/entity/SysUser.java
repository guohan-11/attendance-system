package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long userId;
    private String username;
    private String password;
    private String role;        // admin / employee
    @TableField(exist = false)
    private String jobNo;       // 关联员工工号（按用户名匹配）
    private Integer status;
    private LocalDateTime createTime;
}
