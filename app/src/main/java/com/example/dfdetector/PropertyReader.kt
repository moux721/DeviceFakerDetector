package com.example.dfdetector

import java.lang.reflect.Method

object PropertyReader {

    init {
        System.loadLibrary("dfnative")
    }

    external fun nativeGet(key: String): String?

    fun read(key: String): String? {
        val nativeValue = runCatching { nativeGet(key) }.getOrNull()
        if (!nativeValue.isNullOrBlank()) {
            return nativeValue
        }

        return try {
            val cls = Class.forName("android.os.SystemProperties")
            val method: Method = cls.getMethod("get", String::class.java)
            method.invoke(null, key) as? String
        } catch (_: Throwable) {
            null
        }
    }
}
