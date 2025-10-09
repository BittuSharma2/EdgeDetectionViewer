package com.example.edgedetectionviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.SurfaceTexture;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import org.opencv.android.OpenCVLoader;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 200;

    private GLSurfaceView glSurfaceView;
    private CameraHandler cameraHandler;

    // --- CHANGE IS HERE ---
    /**
     * A native method that is implemented by the 'edge' native library,
     * which is packaged with this application. This function will process the camera frame.
     * @param textureId The ID of the OpenGL texture containing the camera frame.
     * @param width The width of the frame.
     * @param height The height of the frame.
     */
    public native void processFrame(int textureId, int width, int height);
    public native void onSurfaceCreated();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Make the activity fullscreen
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        setContentView(R.layout.activity_main);

        // Find our GLSurfaceView from the layout
        glSurfaceView = findViewById(R.id.gl_surface_view);

        // Try to load OpenCV and our native library
        if (OpenCVLoader.initDebug()) {
            Log.i(TAG, "OpenCV loaded successfully");
            System.loadLibrary("edge");
            Log.i(TAG, "Native library loaded successfully");
        } else {
            Log.e(TAG, "OpenCV initialization failed!");
        }

        // Check for camera permissions
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted, so request it
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST_CODE);
        } else {
            // Permission has already been granted, proceed with setup
            initializeApp();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission was granted, proceed with setup
                initializeApp();
            } else {
                // Permission denied. Show a message and close the app.
                Toast.makeText(this, "Camera permission is required to run this app", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    private void initializeApp() {
        Log.d(TAG, "Permissions granted, initializing app.");

        // Set the OpenGL ES version to 2.0
        glSurfaceView.setEGLContextClientVersion(2);

        // Create an instance of our new renderer
        CameraRenderer renderer = new CameraRenderer(this);

        // Set the renderer for the GLSurfaceView
        glSurfaceView.setRenderer(renderer);

        // Set the render mode to only draw when there's a new frame.
        glSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);

        // Create an instance of our camera handler
        cameraHandler = new CameraHandler();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (glSurfaceView != null) {
            glSurfaceView.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (glSurfaceView != null) {
            glSurfaceView.onPause();
        }
        // Release the camera when the app is paused.
        if (cameraHandler != null) {
            cameraHandler.releaseCamera();
        }
    }

    /**
     * This method is called by our CameraRenderer when the SurfaceTexture is ready.
     * We will use this to start the camera in the next step.
     * @param surfaceTexture The prepared SurfaceTexture from the renderer.
     */
    public void onSurfaceTextureCreated(SurfaceTexture surfaceTexture) {
        Log.d(TAG, "SurfaceTexture created. Ready to start camera.");
        // Start the camera now that the rendering surface is available.
        if (cameraHandler != null) {
            cameraHandler.startCamera(surfaceTexture);
        }
    }

    /**
     * A helper method to allow our renderer to access the GLSurfaceView.
     * @return The instance of our GLSurfaceView.
     */
    public GLSurfaceView getGLSurfaceView() {
        return glSurfaceView;
    }
}