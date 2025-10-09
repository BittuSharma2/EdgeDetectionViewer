#include <jni.h>
#include <string>
#include <opencv2/core.hpp> // Include a core OpenCV header

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_realtimeedgedetection_MainActivity_stringFromJNI(
        JNIEnv* env,
        jobject /* this */) {

    // Use an OpenCV function to get the library version
    std::string version = cv::getVersionString();
    std::string hello = "Hello from C++.\nUsing OpenCV version: " + version;
    return env->NewStringUTF(hello.c_str());
}