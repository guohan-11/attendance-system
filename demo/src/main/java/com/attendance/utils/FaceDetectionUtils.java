package com.attendance.utils;

import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;
import org.springframework.core.io.ClassPathResource;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import static org.bytedeco.opencv.global.opencv_imgproc.*;
import static org.opencv.core.CvType.CV_8U;

public class FaceDetectionUtils {

    private static CascadeClassifier faceCascade;

    static {
        try {
            ClassPathResource resource = new ClassPathResource("haarcascade_frontalface_default.xml");
            // 复制到临时文件
            File tempFile = File.createTempFile("haarcascade_", ".xml");
            try (InputStream in = resource.getInputStream();
                 FileOutputStream out = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[1024];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
            }
            faceCascade = new CascadeClassifier(tempFile.getAbsolutePath());
            if (!faceCascade.empty()) {
                System.out.println("✅ 人脸检测模型加载成功");
            } else {
                System.err.println("❌ 模型加载失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Rect detectFace(Mat image) {
        if (faceCascade == null || faceCascade.empty()) {
            System.err.println("❌ faceCascade 未初始化");
            return null;
        }
        Mat gray = new Mat();
        cvtColor(image, gray, COLOR_BGR2GRAY);
        RectVector faces = new RectVector();
        faceCascade.detectMultiScale(gray, faces, 1.1, 3, 0, new Size(30, 30), new Size(0, 0));
        if (faces.size() == 0) return null;
        return faces.get(0);
    }

    public static Mat preprocessFace(Mat image, Rect faceRect) {
        // 扩大人脸区域（扩展 50%，确保包含完整人脸）
        int expandX = (int)(faceRect.width() * 0.8);
        int expandY = (int)(faceRect.height() * 0.8);

        int x = Math.max(0, faceRect.x() - expandX);
        int y = Math.max(0, faceRect.y() - expandY);
        int w = Math.min(image.cols() - x, faceRect.width() + 2 * expandX);
        int h = Math.min(image.rows() - y, faceRect.height() + 2 * expandY);
        Rect expandedRect = new Rect(x, y, w, h);

        Mat faceROI = new Mat(image, expandedRect);
        Mat gray = new Mat();
        cvtColor(faceROI, gray, COLOR_BGR2GRAY);
        Mat resized = new Mat();
        resize(gray, resized, new Size(300, 300));

        if (resized.type() != CV_8U) {
            Mat converted = new Mat();
            resized.convertTo(converted, CV_8U);
            return converted;
        }
        return resized;
    }
}