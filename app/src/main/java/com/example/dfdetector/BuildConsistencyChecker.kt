package com.example.dfdetector

import android.os.Build

object BuildConsistencyChecker {

    fun check(): List<CheckResult> {
        val results = mutableListOf<CheckResult>()

        val javaValues = mapOf(
            "MODEL" to Build.MODEL,
            "BRAND" to Build.BRAND,
            "MANUFACTURER" to Build.MANUFACTURER,
            "DEVICE" to Build.DEVICE,
            "FINGERPRINT" to Build.FINGERPRINT,
            "INCREMENTAL" to Build.VERSION.INCREMENTAL,
            "SDK" to Build.VERSION.SDK_INT.toString(),
            "RELEASE" to Build.VERSION.RELEASE
        )

        val propertyKeys = mapOf(
            "MODEL" to "ro.product.model",
            "BRAND" to "ro.product.brand",
            "MANUFACTURER" to "ro.product.manufacturer",
            "DEVICE" to "ro.product.device",
            "FINGERPRINT" to "ro.build.fingerprint",
            "INCREMENTAL" to "ro.build.version.incremental",
            "SDK" to "ro.build.version.sdk",
            "RELEASE" to "ro.build.version.release"
        )

        javaValues.forEach { (field, javaValue) ->
            val key = propertyKeys[field] ?: return@forEach
            val propertyValue = PropertyReader.read(key)

            when {
                propertyValue.isNullOrBlank() -> {
                    results += CheckResult(
                        "$field 属性不可读",
                        RiskLevel.INFO,
                        "无法读取对应系统属性，可能受权限、SELinux 或隐藏方案限制",
                        "Java=$javaValue; Property=$propertyValue"
                    )
                }

                !javaValue.equals(propertyValue, ignoreCase = true) -> {
                    results += CheckResult(
                        "$field 不一致",
                        RiskLevel.MEDIUM,
                        "Java 层与原生系统属性返回值不同",
                        "Java=$javaValue\nProperty=$propertyValue"
                    )
                }
            }
        }

        return results
    }
}
