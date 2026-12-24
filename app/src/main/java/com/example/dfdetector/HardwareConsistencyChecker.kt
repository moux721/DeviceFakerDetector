package com.example.dfdetector

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.util.DisplayMetrics
import android.view.Display

object HardwareConsistencyChecker {

    fun check(context: Context): List<CheckResult> {
        val results = mutableListOf<CheckResult>()

        try {
            val display: Display? = context.display
            val metrics = DisplayMetrics()
            display?.getRealMetrics(metrics)

            val displayInfo = buildString {
                append("width=${metrics.widthPixels}, ")
                append("height=${metrics.heightPixels}, ")
                append("densityDpi=${metrics.densityDpi}, ")
                append("refreshRate=${display?.refreshRate}")
            }

            results += CheckResult(
                "屏幕参数",
                RiskLevel.INFO,
                "记录当前实际显示参数，可与伪造机型公开参数人工比对",
                displayInfo
            )
        } catch (e: Exception) {
            results += CheckResult(
                "无法读取屏幕参数",
                RiskLevel.INFO,
                e.message ?: "未知错误"
            )
        }

        try {
            val sensorManager =
                context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

            val sensors = sensorManager.getSensorList(Sensor.TYPE_ALL)

            val sensorSummary = sensors.take(20).joinToString("\n") { sensor ->
                "${sensor.name} | ${sensor.vendor} | type=${sensor.type} | range=${sensor.maximumRange}"
            }

            results += CheckResult(
                "传感器信息",
                RiskLevel.INFO,
                "记录传感器列表；若与声称机型明显不符，可作为风险信号",
                "count=${sensors.size}\n$sensorSummary"
            )
        } catch (e: Exception) {
            results += CheckResult(
                "无法读取传感器",
                RiskLevel.INFO,
                e.message ?: "未知错误"
            )
        }

        results += CheckResult(
            "CPU 架构",
            RiskLevel.INFO,
            "记录 ABI 与硬件信息，可与伪造机型公开规格比对",
            "SUPPORTED_ABIS=${Build.SUPPORTED_ABIS.joinToString(",")}\n" +
                "HARDWARE=${Build.HARDWARE}\nBOARD=${Build.BOARD}"
        )

        return results
    }
}
