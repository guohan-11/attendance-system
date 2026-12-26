package com.attendance.service;

import com.attendance.entity.SysUser;
import com.baomidou.mybatisplus.extension.service.IService;

public interface SysUserService extends IService<SysUser> {
    SysUser getByUsername(String username);
}
