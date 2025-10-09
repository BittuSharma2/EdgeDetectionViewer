package com.example.edgedetectionviewer;

import android.graphics.SurfaceTexture;
import android.opengl.GLES11Ext;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.util.Log;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class CameraRenderer implements GLSurfaceView.Renderer, SurfaceTexture.OnFrameAvailableListener {

    private static final String TAG = "CameraRenderer";

    private final MainActivity activity;
    private SurfaceTexture surfaceTexture;
    private int glTextureId = 0;
    private boolean isFrameAvailable = false;

    // --- ADD THESE VARIABLES ---
    private int viewWidth = 0;
    private int viewHeight = 0;

    public CameraRenderer(MainActivity activity) {
        this.activity = activity;
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        // Generate an OpenGL texture ID
        int[] textures = new int[1];
        GLES20.glGenTextures(1, textures, 0);
        glTextureId = textures[0];

        // Bind the texture to the GL_TEXTURE_EXTERNAL_OES target
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, glTextureId);

        // This is the magic that connects the camera frames to our OpenGL texture
        surfaceTexture = new SurfaceTexture(glTextureId);
        surfaceTexture.setOnFrameAvailableListener(this);

        // Pass the created SurfaceTexture back to the MainActivity
        activity.onSurfaceTextureCreated(surfaceTexture);

        // Call the native method to set up C++ side OpenGL stuff
        activity.onSurfaceCreated();
        Log.d(TAG, "Surface created, GL Texture ID: " + glTextureId);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);

        // --- CHANGE IS HERE ---
        // Store the new dimensions
        this.viewWidth = width;
        this.viewHeight = height;
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        // Clear the screen with a black color
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        // Check if a new frame is available and update the texture
        synchronized (this) {
            if (isFrameAvailable) {
                surfaceTexture.updateTexImage();
                isFrameAvailable = false;
            }
        }

        // --- CHANGE IS HERE ---
        // Call the C++ processing function if the view is ready.
        if (viewWidth > 0 && viewHeight > 0) {
            activity.processFrame(glTextureId, viewWidth, viewHeight);
        }
    }

    @Override
    public synchronized void onFrameAvailable(SurfaceTexture surfaceTexture) {
        // A new frame is available from the camera. Request a render.
        isFrameAvailable = true;
        activity.getGLSurfaceView().requestRender();
    }
}