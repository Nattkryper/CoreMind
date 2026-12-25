cmake_minimum_required(VERSION 3.22.1)
project(local_inference LANGUAGES C CXX)

# Baseline ARMv8.0 for older phones. Never probe the build machine for CPU extensions.
foreach(flag BUILD_SHARED_LIBS GGML_NATIVE GGML_OPENMP GGML_CPU_KLEIDIAI
             GGML_CPU_REPACK GGML_BACKEND_DL GGML_RPC LLAMA_OPENSSL LLAMA_BUILD_COMMON
             LLAMA_BUILD_TESTS LLAMA_BUILD_TOOLS LLAMA_BUILD_SERVER LLAMA_BUILD_EXAMPLES
             LLAMA_BUILD_APP LLAMA_SUBPROCESS)
    set(${flag} OFF CACHE BOOL "" FORCE)
endforeach()
set(CMAKE_POSITION_INDEPENDENT_CODE ON)
set(GGML_CPU_ARM_ARCH armv8-a CACHE STRING "" FORCE)
set(CMAKE_OBJECT_PATH_MAX 240)

# Keep JNI debuggable while avoiding unoptimized tensor kernels in phone tests.
if(CMAKE_BUILD_TYPE STREQUAL "Debug")
    set(CMAKE_C_FLAGS_DEBUG "${CMAKE_C_FLAGS_DEBUG} -O2")
    set(CMAKE_CXX_FLAGS_DEBUG "${CMAKE_CXX_FLAGS_DEBUG} -O2")
endif()

# Upstream v1.2.0. An offline source checkout can be supplied via LLAMA_SOURCE.
if(LLAMA_SOURCE)
    add_subdirectory("${LLAMA_SOURCE}" ll EXCLUDE_FROM_ALL)
else()
    include(FetchContent)
    set(archive "https://codeload.github.com/ggml-org/llama.cpp/tar.gz/7b923e60af99239b876f33c192b736623ab573cf")
    get_filename_component(local "${CMAKE_CURRENT_SOURCE_DIR}/../../../../.tools/llama.tgz" ABSOLUTE)
    if(EXISTS "${local}")
        set(archive "${local}")
    endif()
    FetchContent_Declare(ll URL "${archive}" TLS_VERIFY ON
        URL_HASH SHA256=f9de435f3b356d0be32198a3db551c100dcf2f6a4c85afb9c0f69a986a422fc0)
    FetchContent_MakeAvailable(ll)
endif()

add_library(local_engine SHARED inference.cpp)
target_compile_features(local_engine PRIVATE cxx_std_17)
target_compile_options(local_engine PRIVATE -Wall -Wextra -Werror)
target_link_libraries(local_engine PRIVATE llama)
target_link_options(local_engine PRIVATE "-Wl,-z,max-page-size=16384")
