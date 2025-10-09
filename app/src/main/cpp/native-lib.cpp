#include <jni.h>
#include <string>
#include <opencv2/core.hpp> // Include a core OpenCV header
#include <android/log.h>
#include <GLES2/gl2.h>

extern "C" JNIEXPORT void JNICALL
Java_com_example_edgedetectionviewer_MainActivity_processFrame(
        JNIEnv* env,
        jobject /* this */,
        jint textureId,
        jint width,
        jint height) {

    // This is a simple log to prove that we are receiving the call from Java.
    // In the next step, we will replace this with actual image processing code.
    __android_log_print(ANDROID_LOG_DEBUG, "native-lib",
                        "Frame received in C++. Texture ID: %d, Width: %d, Height: %d",
                        textureId, width, height);
}