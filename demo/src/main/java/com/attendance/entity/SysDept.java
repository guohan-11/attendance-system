package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("sys_dept")
public class SysDept {
    @TableId(type = IdType.AUTO)
    private Long deptId;
    private String deptName;
    private Long parentId;
    private Integer sort;
    private Integer status;
}
