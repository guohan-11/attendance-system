package com.attendance.service;

import com.attendance.entity.Emp;
import com.attendance.mapper.EmpMapper;
import org.bytedeco.javacpp.DoublePointer;
import org.bytedeco.javacpp.IntPointer;
import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.bytedeco.opencv.global.opencv_imgcodecs.*;
import static org.bytedeco.opencv.global.opencv_imgproc.*;
import static org.bytedeco.opencv.global.opencv_core.*;

@Service
public class FaceTrainingService {

    private final EmpMapper empMapper;
    private LBPHFaceRecognizer recognizer;
    private boolean isModelTrained = false;
    private static final int IMG_WIDTH = 640;   // 与摄像头分辨率一致
    private static final int IMG_HEIGHT = 480;

    public FaceTrainingService(EmpMapper empMapper) {
        this.empMapper = empMapper;
    }

    @PostConstruct
    public void init() {
        recognizer = LBPHFaceRecognizer.create();
        trainAll();
    }

    // ========== 注册 ==========
    public void registerFace(Long empId, Mat faceImage) {
        // 保存原始图片
        String baseDir = System.getProperty("user.dir") + "/faces/";
        String originalDir = baseDir + "original/" + empId;
        File dir = new File(originalDir);
        if (!dir.exists()) dir.mkdirs();
        String originalPath = originalDir + "/" + System.currentTimeMillis() + "_original.jpg";
        imwrite(originalPath, faceImage);
        System.out.println("✅ 原始图片保存: " + originalPath);

        // 重新训练模型（包含新图片）
        trainAll();
    }

    // ========== 训练模型 ==========
    public void trainAll() {
        List<Mat> images = new ArrayList<>();
        List<Integer> labels = new ArrayList<>();
        List<Emp> emps = empMapper.selectList(null);
        String baseDir = System.getProperty("user.dir") + "/faces/original/";

        for (Emp emp : emps) {
            String dir = baseDir + emp.getId();
            File folder = new File(dir);
            if (!folder.exists()) continue;
            File[] files = folder.listFiles();
            if (files == null) continue;
            for (File file : files) {
                Mat img = imread(file.getAbsolutePath(), IMREAD_COLOR);
                if (img.empty()) {
                    System.out.println("❌ 读取失败: " + file.getName());
                    continue;
                }
                // 转灰度
                Mat gray = new Mat();
                cvtColor(img, gray, COLOR_BGR2GRAY);
                // 统一尺寸（640x480）
                Mat resized = new Mat();
                resize(gray, resized, new Size(IMG_WIDTH, IMG_HEIGHT));
                images.add(resized);
                labels.add(emp.getId().intValue());
                System.out.println("✅ 加载图片: " + file.getName());
            }
        }

        if (!images.isEmpty()) {
            MatVector matVector = new MatVector(images.size());
            for (int i = 0; i < images.size(); i++) {
                matVector.put(i, images.get(i));
            }
            Mat labelsMat = new Mat(labels.size(), 1, CV_32SC1);
            for (int i = 0; i < labels.size(); i++) {
                labelsMat.ptr(i, 0).putInt(labels.get(i));
            }
            recognizer.train(matVector, labelsMat);
            isModelTrained = true;
            System.out.println("✅ 模型训练完成，共 " + images.size() + " 张图片");
        } else {
            isModelTrained = false;
            System.out.println("⚠️ 未找到训练图片，模型未训练");
        }
    }

    // ========== 识别（打卡） ==========
    public Long recognize(Mat faceImage) {
        if (!isModelTrained) {
            System.out.println("❌ 模型未训练");
            return null;
        }

        // 转灰度
        Mat gray = new Mat();
        cvtColor(faceImage, gray, COLOR_BGR2GRAY);
        // 统一尺寸（640x480）
        Mat resized = new Mat();
        resize(gray, resized, new Size(IMG_WIDTH, IMG_HEIGHT));

        IntPointer label = new IntPointer(1);
        DoublePointer confidence = new DoublePointer(1);
        try {
            recognizer.predict(resized, label, confidence);
            System.out.println("预测: label=" + label.get() + ", confidence=" + confidence.get());
            // 置信度越低越相似，80 是经验值，可调
            if (confidence.get() < 80) {
                return (long) label.get();
            } else {
                System.out.println("置信度过高，匹配失败");
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}