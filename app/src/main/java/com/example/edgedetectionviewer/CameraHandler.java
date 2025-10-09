package com.example.edgedetectionviewer;

import android.graphics.SurfaceTexture;
import android.hardware.Camera;
import android.util.Log;
import java.io.IOException;
import java.util.List;

public class CameraHandler {

    private static final String TAG = "CameraHandler";
    private Camera camera = null;

    public void startCamera(SurfaceTexture surfaceTexture) {
        // Find the back-facing camera
        int cameraId = -1;
        int numberOfCameras = Camera.getNumberOfCameras();
        for (int i = 0; i < numberOfCameras; i++) {
            Camera.CameraInfo info = new Camera.CameraInfo();
            Camera.getCameraInfo(i, info);
            if (info.facing == Camera.CameraInfo.CAMERA_FACING_BACK) {
                Log.d(TAG, "Back-facing camera found");
                cameraId = i;
                break;
            }
        }

        if (cameraId == -1) {
            Log.e(TAG, "No back-facing camera found!");
            return;
        }

        // Open the camera
        try {
            camera = Camera.open(cameraId);
        } catch (Exception e) {
            Log.e(TAG, "Failed to open camera: " + e.getMessage());
            return;
        }

        // Set camera parameters
        Camera.Parameters params = camera.getParameters();
        List<String> focusModes = params.getSupportedFocusModes();
        if (focusModes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO)) {
            params.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO);
        }

        // Find an optimal preview size (you can customize this)
        Camera.Size previewSize = getOptimalPreviewSize(params.getSupportedPreviewSizes(), 1280, 720);
        if (previewSize != null) {
            params.setPreviewSize(previewSize.width, previewSize.height);
        }

        camera.setParameters(params);

        // Start the preview
        try {
            camera.setPreviewTexture(surfaceTexture);
            camera.startPreview();
            Log.i(TAG, "Camera preview started.");
        } catch (IOException e) {
            Log.e(TAG, "Failed to start camera preview: " + e.getMessage());
        }
    }

    // Helper method to find a good preview size
    private Camera.Size getOptimalPreviewSize(List<Camera.Size> sizes, int w, int h) {
        final double ASPECT_TOLERANCE = 0.1;
        double targetRatio = (double) w / h;
        if (sizes == null) return null;

        Camera.Size optimalSize = null;
        double minDiff = Double.MAX_VALUE;

        for (Camera.Size size : sizes) {
            double ratio = (double) size.width / size.height;
            if (Math.abs(ratio - targetRatio) > ASPECT_TOLERANCE) continue;
            if (Math.abs(size.height - h) < minDiff) {
                optimalSize = size;
                minDiff = Math.abs(size.height - h);
            }
        }

        if (optimalSize == null) {
            minDiff = Double.MAX_VALUE;
            for (Camera.Size size : sizes) {
                if (Math.abs(size.height - h) < minDiff) {
                    optimalSize = size;
                    minDiff = Math.abs(size.height - h);
                }
            }
        }
        return optimalSize;
    }

    public void releaseCamera() {
        if (camera != null) {
            camera.stopPreview();
            camera.release();
            camera = null;
            Log.i(TAG, "Camera released.");
        }
    }
}