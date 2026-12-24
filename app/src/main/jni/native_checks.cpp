#include <jni.h>
#include <sys/system_properties.h>
#include <cstring>

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_dfdetector_PropertyReader_nativeGet(
    JNIEnv* env,
    jobject,
    jstring key
) {
    if (key == nullptr) {
        return nullptr;
    }

    const char* cKey = env->GetStringUTFChars(key, nullptr);
    if (cKey == nullptr) {
        return nullptr;
    }

    char value[PROP_VALUE_MAX] = {};
    int len = __system_property_get(cKey, value);
    env->ReleaseStringUTFChars(key, cKey);

    if (len <= 0) {
        return nullptr;
    }

    return env->NewStringUTF(value);
}
