package com.attendance.controller;

import com.attendance.entity.Emp;
import com.attendance.service.EmpService;
import com.attendance.service.FaceTrainingService;
import com.attendance.vo.Result;
import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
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

    @PostMapping("/register")
    public Result registerFace(@RequestParam("empId") Long empId,
                               @RequestParam("file") MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            Mat image = imdecode(new Mat(bytes), IMREAD_COLOR);
            if (image.empty()) return Result.error("图片无效");
            faceTrainingService.registerFace(empId, image);
            return Result.success("人脸注册成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (IllegalStateException e) {
            return Result.error(e.getMessage());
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
            FaceTrainingService.RecognitionResult result = faceTrainingService.recognize(image);
            if (result.empId() == null) {
                String msg;
                if (result.confidence() >= 0) {
                    msg = String.format(Locale.ROOT, "未识别到已登记人员（相似度 %.2f）", result.confidence());
                } else {
                    msg = "人脸识别失败，请确认正脸出现在画面中";
                }
                return Result.error(msg);
            }
            Emp emp = empService.getById(result.empId());
            if (emp == null) return Result.error("员工不存在");
            // 这里只负责人脸验证，由前端拿到工号后再统一调用 /record/clock 写入一条记录
            Map<String, Object> data = new HashMap<>();
            data.put("jobNo", emp.getJobNo());
            data.put("empName", emp.getEmpName());
            String msg = "人脸识别成功，欢迎 " + emp.getEmpName();
            if (result.confidence() >= 0) {
                msg += String.format(Locale.ROOT, "（相似度 %.2f）", result.confidence());
            }
            return Result.success(msg, data);
        } catch (IOException e) {
            return Result.error("图片处理失败");
        }
    }
}
