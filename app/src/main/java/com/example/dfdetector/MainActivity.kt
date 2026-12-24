package com.example.dfdetector

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val reportView = findViewById<TextView>(R.id.report)
        val button = findViewById<Button>(R.id.detectButton)

        button.setOnClickListener {
            val report = DetectorEngine(this).run()

            val text = buildString {
                append("风险评分：${report.score}\n\n")
                report.results.forEach { result ->
                    append("【${result.risk}】${result.name}\n")
                    append("${result.message}\n")
                    if (result.evidence.isNotBlank()) {
                        append("证据：${result.evidence}\n")
                    }
                    append("\n")
                }
                append("说明：本工具仅用于本地风险排查。单一信号不能证明 Device Faker 已运行；")
                append("生产环境建议结合 Play Integrity、硬件证明、服务端风控和行为分析。")
            }

            reportView.text = text
        }
    }
}
