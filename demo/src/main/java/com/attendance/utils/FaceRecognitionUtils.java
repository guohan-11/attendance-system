package com.attendance.utils;

import org.bytedeco.javacpp.FloatPointer;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.MatVector;
import org.bytedeco.opencv.opencv_core.Scalar;
import org.bytedeco.opencv.opencv_core.Size;
import org.bytedeco.opencv.opencv_core.StringVector;
import org.bytedeco.opencv.opencv_dnn.Net;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.bytedeco.opencv.global.opencv_calib3d.estimateAffinePartial2D;
import static org.bytedeco.opencv.global.opencv_core.BORDER_CONSTANT;
import static org.bytedeco.opencv.global.opencv_core.CV_32F;
import static org.bytedeco.opencv.global.opencv_core.CV_32FC2;
import static org.bytedeco.opencv.global.opencv_core.copyMakeBorder;
import static org.bytedeco.opencv.global.opencv_dnn.blobFromImage;
import static org.bytedeco.opencv.global.opencv_dnn.readNetFromONNX;
import static org.bytedeco.opencv.global.opencv_imgproc.warpAffine;

/**
 * 基于 YuNet（五点人脸检测）和 SFace（128 维人脸特征）的人脸识别工具。
 * 模型来自 OpenCV Zoo，许可证见 src/main/resources/models/LICENSE-*.txt。
 */
public final class FaceRecognitionUtils {

    private static final String YUNET_RESOURCE = "models/face_detection_yunet_2023mar.onnx";
    private static final String SFACE_RESOURCE = "models/face_recognition_sface_2021dec.onnx";
    private static final float DETECT_SCORE_THRESHOLD = 0.8f;
    private static final float NMS_THRESHOLD = 0.3f;
    private static final float[] ALIGN_TEMPLATE = {
            38.2946f, 51.6963f,
            73.5318f, 51.5014f,
            56.0252f, 71.7366f,
            41.5493f, 92.3655f,
            70.7299f, 92.2041f
    };
    private static final Object MODEL_LOCK = new Object();
    private static final Net YUNET;
    private static final Net SFACE;
    private static final boolean AVAILABLE;

    static {
        Net yunet = null;
        Net sface = null;
        boolean available = false;
        try {
            File yunetFile = extractModel(YUNET_RESOURCE);
            File sfaceFile = extractModel(SFACE_RESOURCE);
            yunet = readNetFromONNX(yunetFile.getAbsolutePath());
            sface = readNetFromONNX(sfaceFile.getAbsolutePath());
            available = !yunet.empty() && !sface.empty();
            if (available) {
                System.out.println("✅ 人脸检测模型 YuNet 和人脸特征模型 SFace 加载成功");
            } else {
                System.err.println("❌ 人脸模型加载失败");
            }
        } catch (Throwable e) {
            System.err.println("❌ 人脸模型初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
        YUNET = yunet;
        SFACE = sface;
        AVAILABLE = available;
    }

    private FaceRecognitionUtils() {
    }

    public static boolean isAvailable() {
        return AVAILABLE;
    }

    public record DetectedFace(float x, float y, float w, float h, float score, float[] landmarks) {
    }

    /**
     * 检测图片中置信度最高的人脸；没有人脸或模型不可用时返回 null。
     */
    public static DetectedFace detectFace(Mat image) {
        if (!AVAILABLE || image == null || image.empty()) return null;
        synchronized (MODEL_LOCK) {
            return detectFaceInternal(image);
        }
    }

    /**
     * 检测、按五点对齐并提取单位化的人脸特征；没有正脸时返回 null。
     */
    public static float[] extractEmbedding(Mat image) {
        if (!AVAILABLE || image == null || image.empty()) return null;
        synchronized (MODEL_LOCK) {
            DetectedFace face = detectFaceInternal(image);
            if (face == null) return null;
            Mat aligned = alignFace(image, face);
            return embedAligned(aligned);
        }
    }

    private static DetectedFace detectFaceInternal(Mat image) {
        int width = image.cols();
        int height = image.rows();
        int padW = ((width - 1) / 32 + 1) * 32;
        int padH = ((height - 1) / 32 + 1) * 32;
        Mat padded = new Mat();
        copyMakeBorder(image, padded, 0, padH - height, 0, padW - width,
                BORDER_CONSTANT, new Scalar(0.0));
        YUNET.setInput(blobFromImage(padded));
        MatVector outputs = new MatVector(12);
        YUNET.forward(outputs, new StringVector(
                "cls_8", "cls_16", "cls_32",
                "obj_8", "obj_16", "obj_32",
                "bbox_8", "bbox_16", "bbox_32",
                "kps_8", "kps_16", "kps_32"));
        int[] strides = {8, 16, 32};
        List<DetectedFace> candidates = new ArrayList<>();
        for (int s = 0; s < strides.length; s++) {
            float[] cls = toFloats(outputs.get(s));
            float[] obj = toFloats(outputs.get(s + 3));
            float[] bbox = toFloats(outputs.get(s + 6));
            float[] kps = toFloats(outputs.get(s + 9));
            int cols = padW / strides[s];
            int rows = padH / strides[s];
            int total = rows * cols;
            if (cls.length < total || obj.length < total
                    || bbox.length < total * 4 || kps.length < total * 10) {
                continue;
            }
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    int idx = row * cols + col;
                    float clsScore = Math.max(0f, Math.min(1f, cls[idx]));
                    float objScore = Math.max(0f, Math.min(1f, obj[idx]));
                    float score = (float) Math.sqrt(clsScore * objScore);
                    if (score < DETECT_SCORE_THRESHOLD) continue;
                    float cx = (col + bbox[idx * 4]) * strides[s];
                    float cy = (row + bbox[idx * 4 + 1]) * strides[s];
                    float w = (float) Math.exp(bbox[idx * 4 + 2]) * strides[s];
                    float h = (float) Math.exp(bbox[idx * 4 + 3]) * strides[s];
                    float[] landmarks = new float[10];
                    for (int n = 0; n < 5; n++) {
                        landmarks[2 * n] = (kps[idx * 10 + 2 * n] + col) * strides[s];
                        landmarks[2 * n + 1] = (kps[idx * 10 + 2 * n + 1] + row) * strides[s];
                    }
                    candidates.add(new DetectedFace(cx - w / 2, cy - h / 2, w, h, score, landmarks));
                }
            }
        }
        if (candidates.isEmpty()) return null;
        candidates.sort(Comparator.comparingDouble(DetectedFace::score).reversed());
        List<DetectedFace> kept = new ArrayList<>();
        for (DetectedFace candidate : candidates) {
            boolean duplicate = false;
            for (DetectedFace existing : kept) {
                if (iou(candidate, existing) > NMS_THRESHOLD) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) kept.add(candidate);
        }
        return kept.isEmpty() ? null : kept.get(0);
    }

    private static Mat alignFace(Mat image, DetectedFace face) {
        FloatPointer srcData = new FloatPointer(face.landmarks());
        FloatPointer dstData = new FloatPointer(ALIGN_TEMPLATE);
        Mat srcPoints = new Mat(5, 1, CV_32FC2, srcData);
        Mat dstPoints = new Mat(5, 1, CV_32FC2, dstData);
        Mat transform = estimateAffinePartial2D(srcPoints, dstPoints);
        Mat aligned = new Mat();
        warpAffine(image, aligned, transform, new Size(112, 112));
        return aligned;
    }

    private static float[] embedAligned(Mat aligned) {
        Mat blob = blobFromImage(aligned, 1.0, new Size(112, 112),
                new Scalar(0.0), true, false, CV_32F);
        SFACE.setInput(blob);
        float[] embedding = toFloats(SFACE.forward());
        return normalize(embedding);
    }

    private static float[] toFloats(Mat mat) {
        FloatBuffer buffer = mat.createBuffer();
        float[] result = new float[(int) (mat.total() * mat.channels())];
        buffer.get(result);
        return result;
    }

    private static float[] normalize(float[] embedding) {
        double norm = 0;
        for (float value : embedding) norm += value * value;
        norm = Math.sqrt(norm);
        if (norm < 1e-9) return new float[embedding.length];
        float[] normalized = new float[embedding.length];
        for (int i = 0; i < embedding.length; i++) {
            normalized[i] = (float) (embedding[i] / norm);
        }
        return normalized;
    }

    public static double cosine(float[] a, float[] b) {
        if (a == null || b == null || a.length != b.length) return -1;
        double dot = 0;
        for (int i = 0; i < a.length; i++) dot += a[i] * b[i];
        return dot;
    }

    private static float iou(DetectedFace a, DetectedFace b) {
        float x1 = Math.max(a.x(), b.x());
        float y1 = Math.max(a.y(), b.y());
        float x2 = Math.min(a.x() + a.w(), b.x() + b.w());
        float y2 = Math.min(a.y() + a.h(), b.y() + b.h());
        float intersection = Math.max(0, x2 - x1) * Math.max(0, y2 - y1);
        return intersection / (a.w() * a.h() + b.w() * b.h() - intersection);
    }

    private static File extractModel(String resourcePath) throws Exception {
        ClassPathResource resource = new ClassPathResource(resourcePath);
        String name = resourcePath.substring(resourcePath.lastIndexOf('/') + 1);
        File temp = File.createTempFile("attendance-", "-" + name);
        temp.deleteOnExit();
        try (InputStream in = resource.getInputStream()) {
            Files.copy(in, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        return temp;
    }
}
