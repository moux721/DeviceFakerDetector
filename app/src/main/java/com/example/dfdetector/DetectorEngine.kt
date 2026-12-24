package com.example.dfdetector

import android.content.Context

class DetectorEngine(private val context: Context) {

    fun run(): RiskReport {
        val results = mutableListOf<CheckResult>()

        results += BuildConsistencyChecker.check()
        results += EnvironmentChecker.check()
        results += HardwareConsistencyChecker.check(context)

        val score = results.sumOf {
            when (it.risk) {
                RiskLevel.INFO -> 0
                RiskLevel.LOW -> 10
                RiskLevel.MEDIUM -> 25
                RiskLevel.HIGH -> 50
            }
        }.coerceIn(0, 100)

        return RiskReport(score, results)
    }
}
