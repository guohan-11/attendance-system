package com.attendance.vo;

import lombok.Data;

@Data
public class FaceRegisterRequest {
    private Long empId;
    private double[] descriptor; // 特征向量数组
}
