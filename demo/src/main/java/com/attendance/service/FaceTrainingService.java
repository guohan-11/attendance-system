package com.attendance.service;

import com.attendance.entity.Emp;
import com.attendance.mapper.EmpMapper;
import com.attendance.utils.FaceRecognitionUtils;
import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.bytedeco.opencv.global.opencv_imgcodecs.IMREAD_COLOR;
import static org.bytedeco.opencv.global.opencv_imgcodecs.imread;
import static org.bytedeco.opencv.global.opencv_imgcodecs.imwrite;

/**
 * 人脸注册与识别服务。
 * 使用 SFace 特征 cosine 相似度判断身份，只有相似度过阈值才认证通过。
 */
@Service
public class FaceTrainingService {

    private final EmpMapper empMapper;
    private volatile Map<Long, List<float[]>> embeddings = Map.of();
    // SFace 官方建议 cosine 阈值约 0.363；测试样本中同一人 0.67~0.84，陌生人 0.08~0.14
    private static final double MATCH_THRESHOLD = 0.40;

    public record RecognitionResult(Long empId, double confidence) {
    }

    public FaceTrainingService(EmpMapper empMapper) {
        this.empMapper = empMapper;
    }

    @PostConstruct
    public void init() {
        trainAll();
    }

    // ========== 注册 ==========
    public void registerFace(Long empId, Mat faceImage) {
        if (!FaceRecognitionUtils.isAvailable()) {
            throw new IllegalStateException("人脸识别模型未加载，无法注册人脸");
        }
        if (FaceRecognitionUtils.extractEmbedding(faceImage) == null) {
            throw new IllegalArgumentException("未检测到清晰正脸，请正对摄像头后重试");
        }

        String baseDir = System.getProperty("user.dir") + "/faces/";
        String originalDir = baseDir + "original/" + empId;
        File dir = new File(originalDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("无法创建人脸照片目录");
        }
        String originalPath = originalDir + "/" + System.currentTimeMillis() + "_original.jpg";
        if (!imwrite(originalPath, faceImage)) {
            throw new IllegalStateException("人脸照片保存失败");
        }
        System.out.println("✅ 原始图片保存: " + originalPath);
        trainAll();
    }

    // ========== 训练模型（提取并缓存所有人脸特征） ==========
    public void trainAll() {
        if (!FaceRecognitionUtils.isAvailable()) {
            embeddings = Map.of();
            System.out.println("⚠️ 人脸模型不可用，跳过人脸特征加载");
            return;
        }
        Map<Long, List<float[]>> newEmbeddings = new LinkedHashMap<>();
        List<Emp> emps = empMapper.selectList(null);
        String baseDir = System.getProperty("user.dir") + "/faces/original/";
        int photoCount = 0;

        for (Emp emp : emps) {
            File folder = new File(baseDir + emp.getId());
            File[] files = folder.listFiles((dir, name) -> {
                String lower = name.toLowerCase();
                return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png");
            });
            if (files == null) continue;
            Arrays.sort(files);
            for (File file : files) {
                Mat img = imread(file.getAbsolutePath(), IMREAD_COLOR);
                if (img.empty()) {
                    System.out.println("❌ 读取失败: " + file.getName());
                    continue;
                }
                float[] embedding = FaceRecognitionUtils.extractEmbedding(img);
                if (embedding == null) {
                    System.out.println("⚠️ 跳过未检测到正脸的图片: " + file.getName());
                    continue;
                }
                newEmbeddings.computeIfAbsent(emp.getId(), id -> new ArrayList<>()).add(embedding);
                photoCount++;
                System.out.println("✅ 加载人脸特征: " + file.getName());
            }
        }
        embeddings = newEmbeddings;
        System.out.println("✅ 人脸特征加载完成，共 " + newEmbeddings.size()
                + " 位员工，" + photoCount + " 张照片");
    }

    // ========== 识别（打卡） ==========
    public RecognitionResult recognize(Mat faceImage) {
        if (!FaceRecognitionUtils.isAvailable()) {
            System.out.println("❌ 人脸模型不可用");
            return new RecognitionResult(null, -1);
        }
        Map<Long, List<float[]>> current = embeddings;
        if (current.isEmpty()) {
            System.out.println("❌ 没有已注册的人脸");
            return new RecognitionResult(null, -1);
        }
        float[] query = FaceRecognitionUtils.extractEmbedding(faceImage);
        if (query == null) {
            System.out.println("❌ 未检测到正脸");
            return new RecognitionResult(null, -1);
        }

        Long bestEmpId = null;
        double bestSimilarity = -1;
        for (Map.Entry<Long, List<float[]>> entry : current.entrySet()) {
            for (float[] stored : entry.getValue()) {
                double similarity = FaceRecognitionUtils.cosine(query, stored);
                if (similarity > bestSimilarity) {
                    bestSimilarity = similarity;
                    bestEmpId = entry.getKey();
                }
            }
        }
        if (bestEmpId != null && bestSimilarity >= MATCH_THRESHOLD) {
            return new RecognitionResult(bestEmpId, bestSimilarity);
        }
        System.out.println("相似度 " + bestSimilarity + " 低于阈值 " + MATCH_THRESHOLD + "，认证失败");
        return new RecognitionResult(null, bestSimilarity);
    }
}
