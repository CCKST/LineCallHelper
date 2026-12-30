package com.example.linecallhelper

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // สร้างหน้าจอ UI แบบง่ายด้วยโค้ด
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(64, 64, 64, 64)
        }

        val titleText = TextView(this).apply {
            text = "LineCallHelper"
            textSize = 24f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }

        statusText = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 48)
        }

        val openSettingsButton = Button(this).apply {
            text = "เปิดหน้าตั้งค่า Accessibility"
            setOnClickListener {
                // พาไปที่หน้าตั้งค่าการเข้าถึง (Accessibility)
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                startActivity(intent)
            }
        }

        layout.addView(titleText)
        layout.addView(statusText)
        layout.addView(openSettingsButton)

        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        updateServiceStatus()
    }

    private fun updateServiceStatus() {
        if (isAccessibilityServiceEnabled()) {
            statusText.text = "สถานะ: เปิดใช้งานแล้ว (พร้อมทำงาน)"
            statusText.setTextColor(Color.parseColor("#2E7D32")) // สีเขียว
        } else {
            statusText.text = "สถานะ: ยังไม่ได้เปิดใช้งาน\nกรุณากดปุ่มด้านล่าง > แอปที่ติดตั้ง > เปิด LineCallHelper"
            statusText.setTextColor(Color.parseColor("#C62828")) // สีแดง
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expectedService = "$packageName/${CallBridgeService::class.java.name}"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            if (splitter.next().equals(expectedService, ignoreCase = true)) {
                return true
            }
        }
        return false
    }
}
