package com.example.dfdetector

data class CheckResult(
    val name: String,
    val risk: RiskLevel,
    val message: String,
    val evidence: String = ""
)

enum class RiskLevel {
    INFO,
    LOW,
    MEDIUM,
    HIGH
}

data class RiskReport(
    val score: Int,
    val results: List<CheckResult>
)
