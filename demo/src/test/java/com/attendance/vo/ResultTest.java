package com.attendance.vo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ResultTest {

    @Test
    void successWrapsDataWithCode200() {
        Object payload = java.util.Map.of("total", 18);

        Result result = Result.success(payload);

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMsg());
        assertEquals(payload, result.getData());
    }

    @Test
    void errorUsesCode500AndMessage() {
        Result result = Result.error("用户名或密码错误");

        assertEquals(500, result.getCode());
        assertEquals("用户名或密码错误", result.getMsg());
        assertNull(result.getData());
    }
}
