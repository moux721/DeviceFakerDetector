package com.example.dfdetector

import android.content.Context

class DetectorEngine(private val context: Context) {

    fun run(): RiskReport {
        val results = mutableListOf<CheckResult>()

        results += BuildConsistencyChecker.check()
        results += EnvironmentChecker.check()
        results += HardwareConsistencyChecker.check(context)

        val score = results.sumOf { result ->
            when (result.risk) {
                RiskLevel.INFO -> 0L
                RiskLevel.LOW -> 10L
                RiskLevel.MEDIUM -> 25L
                RiskLevel.HIGH -> 50L
            }
        }.coerceIn(0L, 100L)

        return RiskReport(score.toInt(), results)
    }
}
