package com.attendance.vo;

import lombok.Data;

@Data
public class FaceClockRequest {
    private double[] descriptor;
    private Integer clockType;
}
