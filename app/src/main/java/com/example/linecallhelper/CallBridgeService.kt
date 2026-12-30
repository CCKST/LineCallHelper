package com.example.linecallhelper

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.media.AudioManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class CallBridgeService : AccessibilityService() {

    private var isHoldingTriggered = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val packageName = event.packageName?.toString() ?: return
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        // ตรวจสอบว่ากำลังใช้งานสายโทรศัพท์จริงอยู่หรือไม่
        val isOnCellularCall = audioManager.mode == AudioManager.MODE_IN_CALL

        // 1. เมื่อตรวจพบว่ามีการเปิดหน้าจอของ LINE ระหว่างคุยสายโทรศัพท์จริง
        if (packageName == "jp.naver.line.android" && isOnCellularCall && !isHoldingTriggered) {
            val rootNode = rootInActiveWindow ?: return
            // ค้นหาว่าอยู่ในหน้าจอโทรของ LINE (เช่น มีปุ่มวางสายหรือตัวจับเวลา)
            if (isLineCallActive(rootNode)) {
                isHoldingTriggered = true
                // สลับไปหน้าจอสายโทรศัพท์หรือค้นหาปุ่มพักสายในแถบแจ้งเตือน
                performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
            }
        }

        // 2. ค้นหาและกดปุ่ม "พักสาย" หรือ "Hold" บนหน้าจอระบบ/Notification
        if (isHoldingTriggered && isOnCellularCall) {
            val rootNode = rootInActiveWindow ?: return
            if (clickHoldButton(rootNode)) {
                // พักสายสำเร็จ รีเซ็ตสถานะเมื่อวางสายในภายหลัง
            }
        }

        // รีเซ็ตสถานะเมื่อไม่มีสายโทรศัพท์จริงแล้ว
        if (!isOnCellularCall) {
            isHoldingTriggered = false
        }
    }

    private fun isLineCallActive(node: AccessibilityNodeInfo): Boolean {
        // ค้นหาคำที่มักปรากฏในหน้าจอ LINE Call (อาจต้องปรับตามภาษาของแอป)
        val keywords = listOf("วางสาย", "End call", "ปิดเสียง", "Mute", "ลำโพง", "Speaker")
        for (keyword in keywords) {
            val nodes = node.findAccessibilityNodeInfosByText(keyword)
            if (!nodes.isNullOrEmpty()) return true
        }
        return false
    }

    private fun clickHoldButton(node: AccessibilityNodeInfo): Boolean {
        val holdKeywords = listOf("พักสาย", "Hold")
        for (keyword in holdKeywords) {
            val nodes = node.findAccessibilityNodeInfosByText(keyword)
            if (!nodes.isNullOrEmpty()) {
                for (target in nodes) {
                    if (target.isClickable) {
                        target.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        return true
                    } else if (target.parent?.isClickable == true) {
                        target.parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        return true
                    }
                }
            }
        }
        return false
    }

    override fun onInterrupt() {}
}
