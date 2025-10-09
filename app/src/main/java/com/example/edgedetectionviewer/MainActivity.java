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
import android.widget.Button; // Import the Button class
import android.widget.Toast;

import org.opencv.android.OpenCVLoader;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 200;

    private GLSurfaceView glSurfaceView;
    private CameraHandler cameraHandler;

    // --- NATIVE METHOD DECLARATIONS ---
    public native void processFrame(int textureId, int width, int height);
    public native void onSurfaceCreated();
    public native void toggleProcessing(); // <-- ADD THIS

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Make the activity fullscreen
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        setContentView(R.layout.activity_main);

        // --- BUTTON SETUP IS HERE ---
        Button toggleButton = findViewById(R.id.toggle_button);
        toggleButton.setOnClickListener(v -> {
            // Call the C++ function to flip the boolean flag
            toggleProcessing();

            // Update the button text to reflect the new state
            if (toggleButton.getText().toString().contains("Raw")) {
                toggleButton.setText("Show Edges");
            } else {
                toggleButton.setText("Show Raw Feed");
            }
        });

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
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST_CODE);
        } else {
            initializeApp();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initializeApp();
            } else {
                Toast.makeText(this, "Camera permission is required to run this app", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    private void initializeApp() {
        Log.d(TAG, "Permissions granted, initializing app.");

        glSurfaceView.setEGLContextClientVersion(2);
        CameraRenderer renderer = new CameraRenderer(this);
        glSurfaceView.setRenderer(renderer);
        glSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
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
        if (cameraHandler != null) {
            cameraHandler.releaseCamera();
        }
    }

    public void onSurfaceTextureCreated(SurfaceTexture surfaceTexture) {
        Log.d(TAG, "SurfaceTexture created. Ready to start camera.");
        if (cameraHandler != null) {
            cameraHandler.startCamera(surfaceTexture);
        }
    }

    public GLSurfaceView getGLSurfaceView() {
        return glSurfaceView;
    }
}