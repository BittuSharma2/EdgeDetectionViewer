<!-- Badges add a professional touch. You can create your own at shields.io -->

<p align="center">
<img alt="Language" src="https://img.shields.io/badge/Language-Java%20%26%20C%2B%2B-blue.svg">
<img alt="Platform" src="https://img.shields.io/badge/Platform-Android-brightgreen.svg">
</p>

**<h1>Real-Time Edge Detection Viewer</h1>**

A high-performance Android application that performs real-time Canny edge detection on a live camera feed using native C++, OpenCV, and renders the output via OpenGL ES.

This project demonstrates a full-stack mobile computer vision pipeline, from camera hardware access and JNI communication to native C++ processing and efficient GPU rendering.

**<h3>🚀 App in Action (Demo)</h3>**

A short demonstration of the application toggling between the processed edge-detection view and the raw camera feed.

![App Demo GIF](link_to_your_demo.gif)

**<h2>✨ Features Implemented</h2>**

**<h3>Android Application</h3>**

  - <h4>Real-Time Camera Feed:</h4> Captures live video from the device's back-facing camera using SurfaceTexture.
  
  - <h4>Native C++ Processing:</h4> All image processing is performed in C++ for maximum performance, linked via the Android NDK.
  
  - <h4>OpenCV Integration:</h4> Utilizes the OpenCV library for robust computer vision tasks.
  
  - <h4>Canny Edge Detection:</h4> Implements the Canny edge detection algorithm to highlight edges in the video feed.
  
  - <h4>OpenGL ES Rendering:</h4> The camera feed and processed frames are rendered efficiently to the screen using OpenGL ES 2.0.
  
  - <h4>(Bonus) Toggle View:</h4> A UI button allows the user to switch seamlessly between the processed edge-detected view and the raw camera feed.
  

**<h2>🛠️ High-Level Architecture</h2>**

**<h3> Android Application Flow</h3>**

The data flows in a clean, one-way pipeline from the camera to the screen on every frame:

  <h4>1. Camera (Java):</h4> The CameraHandler class accesses the camera hardware and is configured to stream its frames to a SurfaceTexture.
  <h4>2. Renderer (Java/OpenGL):</h4> The CameraRenderer class manages the GLSurfaceView. When the SurfaceTexture receives a new frame, it signals the renderer.
  <h4>3. JNI Bridge (Java <-> C++):</h4> The CameraRenderer calls a native method in MainActivity (e.g., processFrame(...)) for each frame, passing the OpenGL texture ID containing the camera image.
    
  <h4>4. Native Processing (C++):</h4>
  
  * The processFrame function in native-lib.cpp receives the texture ID.
  
  * glReadPixels copies the texture data from the GPU into a buffer on the CPU.
    
  * This buffer is wrapped in an OpenCV cv::Mat.
    
  * The Canny edge detection algorithm is applied to the Mat.
  
  * The final black-and-white edge data is converted back to a color format.
    
   <h4>5. Native Rendering (C++/OpenGL):</h4>
   
  * The processed cv::Mat data is uploaded to a new OpenGL texture.
    
  * A simple GLSL shader program is used to draw this final texture onto a full-screen quad, making it visible to the user.
    
        

**<h2>⚙️ Setup and Build Instructions</h3>**

**<h3>Android Application<h3>**

**<h3>Prerequisites:</h3>**

  * Android Studio (Narwhal or newer recommended)

  * Android NDK (installed via the Android Studio SDK Manager)

**<h3>Steps:</h3>**

  **<h4>Clone the repository:</h4>**

    git clone https://github.com/BittuSharma2/EdgeDetectionViewer.git
    
  **<h4>Download OpenCV:</h4>**

  * Download the OpenCV Android SDK (e.g., version 4.x.x) from the official OpenCV website.

  * Unzip the file to a known location.

  **<h4>Integrate OpenCV:</h4>**

  * In Android Studio, select File > New > Import Module....

  * Navigate to the unzipped OpenCV SDK folder and select the sdk/java directory to import it as a module named opencv.

  *  Copy the C++ header files from <OpenCV-SDK>/sdk/native/jni/include into your project's app/src/main/cpp/ directory.

  * Copy the compiled library folders (e.g., arm64-v8a, etc.) from <OpenCV-SDK>/sdk/native/libs into your project's app/src/main/jniLibs/ directory.

  **<h4>Sync and Build:</h4>**

 *  Let Android Studio sync the Gradle project.

  * Build and run the application on a physical Android device or emulator.

