package com.example.dfdetector

import java.io.File

object EnvironmentChecker {

    private val suspiciousPaths = listOf(
        "/data/adb/magisk",
        "/data/adb/ksu",
        "/data/adb/ap",
        "/data/adb/device_faker",
        "/data/adb/modules",
        "/sbin/.magisk",
        "/debug_ramdisk"
    )

    private val suspiciousMapKeywords = listOf(
        "zygisk",
        "magisk",
        "kernelsu",
        "ksu",
        "apatch",
        "lsposed",
        "riru",
        "device_faker",
        "frida"
    )

    fun check(): List<CheckResult> {
        val results = mutableListOf<CheckResult>()

        suspiciousPaths.forEach { path ->
            if (File(path).exists()) {
                results += CheckResult(
                    "发现可疑路径",
                    RiskLevel.HIGH,
                    "检测到 root、模块或 Device Faker 相关目录",
                    path
                )
            }
        }

        try {
            val maps = File("/proc/self/maps").readText()
            suspiciousMapKeywords.forEach { keyword ->
                if (maps.contains(keyword, ignoreCase = true)) {
                    results += CheckResult(
                        "内存映射包含可疑关键字",
                        RiskLevel.MEDIUM,
                        "进程 maps 中发现相关字符串；仅代表环境风险，不能单独证明 Device Faker",
                        keyword
                    )
                }
            }
        } catch (e: Exception) {
            results += CheckResult(
                "无法读取 /proc/self/maps",
                RiskLevel.INFO,
                e.message ?: "未知错误"
            )
        }

        try {
            val mountInfo = File("/proc/self/mountinfo").readText()
            if (mountInfo.contains("overlay", ignoreCase = true)) {
                results += CheckResult(
                    "检测到 overlay 挂载",
                    RiskLevel.LOW,
                    "存在 overlay 文件系统，可能与模块或隐藏方案有关",
                    "mountinfo 中包含 overlay"
                )
            }
        } catch (e: Exception) {
            results += CheckResult(
                "无法读取 mountinfo",
                RiskLevel.INFO,
                e.message ?: "未知错误"
            )
        }

        return results
    }
}
