# Sets the minimum CMake version required for this project.
cmake_minimum_required(VERSION 3.22.1)

# Declares the project name.
project("edge")

# --- THIS IS THE CORRECTED PATH ---
# It now points to the 'include' folder you just created right here inside the 'cpp' directory.
include_directories(${CMAKE_SOURCE_DIR}/include)

# Creates your native library.
add_library(edge SHARED native-lib.cpp)

# Finds the standard Android logging library.
find_library(log-lib log)

# Links your library against the actual compiled OpenCV code and the log library.
target_link_libraries(edge
        opencv_java4
        GLESv2
        ${log-lib})