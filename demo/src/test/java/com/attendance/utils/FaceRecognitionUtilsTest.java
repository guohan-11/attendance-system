package com.attendance.utils;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Scalar;
import org.junit.jupiter.api.Test;

import static org.bytedeco.opencv.global.opencv_core.CV_8UC3;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FaceRecognitionUtilsTest {

    @Test
    void faceModelsAreAvailable() {
        assertTrue(FaceRecognitionUtils.isAvailable());
    }

    @Test
    void returnsNullWhenImageHasNoFace() {
        Mat blank = new Mat(480, 640, CV_8UC3, new Scalar(255, 255, 255, 0));
        try {
            assertNull(FaceRecognitionUtils.detectFace(blank));
            assertNull(FaceRecognitionUtils.extractEmbedding(blank));
        } finally {
            blank.release();
        }
    }
}
