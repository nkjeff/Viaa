#include <jni.h>

extern "C" JNIEXPORT jstring JNICALL
Java_com_nkjeff_viaa_browser_NativeBridge_nativeAbi(JNIEnv *env, jobject /* instance */) {
    return env->NewStringUTF("arm64-v8a");
}
