package com.attendance.controller;

import com.attendance.entity.Emp;
import com.attendance.entity.SysUser;
import com.attendance.service.EmpService;
import com.attendance.service.SysUserService;
import com.attendance.vo.LoginVo;
import com.attendance.vo.Result;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private SysUserService userService;

    @Mock
    private EmpService empService;

    @InjectMocks
    private AuthController authController;

    @Test
    void loginSuccessReturnsUser() {
        SysUser user = new SysUser();
        user.setUsername("admin");
        user.setPassword("123456");
        when(userService.getByUsername("admin")).thenReturn(user);
        Emp emp = new Emp();
        emp.setJobNo("admin");
        when(empService.getByJobNo("admin")).thenReturn(emp);

        Result result = authController.login(login("admin", "123456"));

        assertEquals(200, result.getCode());
        assertSame(user, result.getData());
        assertEquals("admin", user.getJobNo());
        assertNull(user.getPassword());
    }

    @Test
    void loginWithWrongPasswordReturnsError() {
        SysUser user = new SysUser();
        user.setUsername("admin");
        user.setPassword("123456");
        when(userService.getByUsername("admin")).thenReturn(user);

        Result result = authController.login(login("admin", "wrong-password"));

        assertEquals(500, result.getCode());
        assertEquals("用户名或密码错误", result.getMsg());
        assertNull(result.getData());
    }

    @Test
    void loginWithUnknownUserReturnsError() {
        when(userService.getByUsername("nobody")).thenReturn(null);

        Result result = authController.login(login("nobody", "123456"));

        assertEquals(500, result.getCode());
        assertEquals("用户名或密码错误", result.getMsg());
    }

    private LoginVo login(String username, String password) {
        LoginVo vo = new LoginVo();
        vo.setUsername(username);
        vo.setPassword(password);
        return vo;
    }
}
