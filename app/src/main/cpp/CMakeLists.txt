cmake_minimum_required(VERSION 3.22.1)
project(viaa_arch LANGUAGES CXX)

add_library(viaa_arch SHARED native-lib.cpp)

target_compile_features(viaa_arch PRIVATE cxx_std_17)
target_compile_options(viaa_arch PRIVATE -Wall -Wextra -Werror)
