#include <jni.h>
#include <string>
#include <opencv2/core.hpp>
#include <opencv2/imgproc.hpp> // Needed for cvtColor, GaussianBlur, Canny

#include <android/log.h>
#include <GLES2/gl2.h>
#include <GLES2/gl2ext.h> // Needed for GL_TEXTURE_EXTERNAL_OES

// --- OpenGL Shader Code ---
const char* VERTEX_SHADER =
        "attribute vec4 vPosition;\n"
        "attribute vec2 vTexCoord;\n"
        "varying vec2 yuvTexCoords;\n"
        "void main() {\n"
        "  yuvTexCoords = vTexCoord;\n"
        "  gl_Position = vPosition;\n"
        "}\n";

const char* FRAGMENT_SHADER =
        "#extension GL_OES_EGL_image_external : require\n"
        "precision mediump float;\n"
        "uniform samplerExternalOES sTexture;\n"
        "varying vec2 yuvTexCoords;\n"
        "void main() {\n"
        "  gl_FragColor = texture2D(sTexture, yuvTexCoords);\n"
        "}\n";


// --- Helper Functions and Global Variables ---
GLuint simple_shader_program;
GLuint processed_texture_id;
cv::Mat frame_rgba, frame_gray, canny_edges;
bool processing_enabled = true;

// Helper to compile a shader
GLuint compileShader(GLenum type, const char* source) {
    GLuint shader = glCreateShader(type);
    glShaderSource(shader, 1, &source, NULL);
    glCompileShader(shader);
    return shader;
}

// Helper to create a shader program
GLuint createProgram(const char* vs, const char* fs) {
    GLuint vertex_shader = compileShader(GL_VERTEX_SHADER, vs);
    GLuint fragment_shader = compileShader(GL_FRAGMENT_SHADER, fs);
    GLuint program = glCreateProgram();
    glAttachShader(program, vertex_shader);
    glAttachShader(program, fragment_shader);
    glLinkProgram(program);
    return program;
}


// --- JNI Functions ---

// This function is called by the Java button's click listener
extern "C" JNIEXPORT void JNICALL
Java_com_example_edgedetectionviewer_MainActivity_toggleProcessing(JNIEnv* env, jobject /* this */) {
    processing_enabled = !processing_enabled;
}

// Keep this function for testing if needed
extern "C" JNIEXPORT jstring JNICALL
Java_com_example_edgedetectionviewer_MainActivity_stringFromJNI(JNIEnv* env, jobject /* this */) {
    std::string version = cv::getVersionString();
    std::string hello = "Hello from C++.\nUsing OpenCV version: " + version;
    return env->NewStringUTF(hello.c_str());
}

// This function will be called once when the GLSurface is created.
extern "C" JNIEXPORT void JNICALL
Java_com_example_edgedetectionviewer_MainActivity_onSurfaceCreated(JNIEnv* env, jobject /* this */) {
    simple_shader_program = createProgram(VERTEX_SHADER, FRAGMENT_SHADER);

    // Create a texture to hold our processed frame
    glGenTextures(1, &processed_texture_id);
    glBindTexture(GL_TEXTURE_2D, processed_texture_id);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
    __android_log_print(ANDROID_LOG_INFO, "native-lib", "onSurfaceCreated finished.");
}

// This is the main processing function called on every frame.
extern "C" JNIEXPORT void JNICALL
Java_com_example_edgedetectionviewer_MainActivity_processFrame(
        JNIEnv* env,
        jobject /* this */,
        jint textureId,
        jint width,
        jint height) {

    // 1. Read pixels from the input texture (always do this).
    frame_rgba.create(height, width, CV_8UC4);
    glReadPixels(0, 0, width, height, GL_RGBA, GL_UNSIGNED_BYTE, frame_rgba.data);

    // --- CHANGE IS HERE ---
    // 2. Process with OpenCV ONLY if the flag is enabled.
    if (processing_enabled) {
        cv::cvtColor(frame_rgba, frame_gray, cv::COLOR_RGBA2GRAY);
        cv::GaussianBlur(frame_gray, frame_gray, cv::Size(5, 5), 0);
        cv::Canny(frame_gray, canny_edges, 100, 200);
        cv::cvtColor(canny_edges, frame_rgba, cv::COLOR_GRAY2RGBA);
    }
    // If 'processing_enabled' is false, the original 'frame_rgba' is used, showing the raw feed.

    // 3. Upload the resulting data (either processed or raw) to our output texture.
    glBindTexture(GL_TEXTURE_2D, processed_texture_id);
    glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, width, height, 0, GL_RGBA, GL_UNSIGNED_BYTE, frame_rgba.data);

    // 4. Render the texture to the screen (always do this).
    glUseProgram(simple_shader_program);
    GLint position_handle = glGetAttribLocation(simple_shader_program, "vPosition");
    GLint tex_coord_handle = glGetAttribLocation(simple_shader_program, "vTexCoord");
    GLint texture_handle = glGetUniformLocation(simple_shader_program, "sTexture");

    GLfloat vertices[] = {-1.0f, 1.0f, -1.0f, -1.0f, 1.0f, 1.0f, 1.0f, -1.0f};
    GLfloat tex_coords[] = {0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f, 0.0f};

    glVertexAttribPointer(position_handle, 2, GL_FLOAT, false, 0, vertices);
    glEnableVertexAttribArray(position_handle);
    glVertexAttribPointer(tex_coord_handle, 2, GL_FLOAT, false, 0, tex_coords);
    glEnableVertexAttribArray(tex_coord_handle);

    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_EXTERNAL_OES, processed_texture_id);
    glUniform1i(texture_handle, 0);

    glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);

    glDisableVertexAttribArray(position_handle);
    glDisableVertexAttribArray(tex_coord_handle);
}