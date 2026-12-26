package com.attendance.controller;

import com.attendance.entity.Emp;
import com.attendance.service.EmpService;
import com.attendance.service.FaceTrainingService;
import com.attendance.service.AttRecordService;
import com.attendance.entity.AttRecord;
import com.attendance.vo.Result;
import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import static org.bytedeco.opencv.global.opencv_imgcodecs.imdecode;
import static org.opencv.imgcodecs.Imgcodecs.IMREAD_COLOR;

@RestController
@RequestMapping("/api/face")
@CrossOrigin
public class FaceController {

    @Autowired
    private FaceTrainingService faceTrainingService;

    @Autowired
    private EmpService empService;

    @Autowired
    private AttRecordService attRecordService;

    @PostMapping("/register")
    public Result registerFace(@RequestParam("empId") Long empId,
                               @RequestParam("file") MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            Mat image = imdecode(new Mat(bytes), IMREAD_COLOR);
            if (image.empty()) return Result.error("图片无效");
            faceTrainingService.registerFace(empId, image);
            return Result.success("人脸注册成功");
        } catch (IOException e) {
            return Result.error("图片处理失败");
        }
    }

    @PostMapping("/clock")
    public Result clockIn(@RequestParam("file") MultipartFile file,
                          @RequestParam(value = "clockType", defaultValue = "1") Integer clockType) {
        try {
            byte[] bytes = file.getBytes();
            Mat image = imdecode(new Mat(bytes), IMREAD_COLOR);
            if (image.empty()) return Result.error("图片无效");
            Long empId = faceTrainingService.recognize(image);
            if (empId == null) return Result.error("人脸识别失败，请重试");
            Emp emp = empService.getById(empId);
            if (emp == null) return Result.error("员工不存在");
            // 记录打卡...
            AttRecord record = new AttRecord();
            record.setJobNo(emp.getJobNo());
            record.setClockTime(LocalDateTime.now());
            record.setClockType(clockType);
            record.setCreateTime(LocalDateTime.now());
            attRecordService.save(record);
            return Result.success("打卡成功，欢迎 " + emp.getEmpName());
        } catch (IOException e) {
            return Result.error("图片处理失败");
        }
    }
}
