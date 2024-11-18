package com.example.focus

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import android.accessibilityservice.AccessibilityServiceInfo
import android.util.Log
import android.widget.Toast

class MagnificationAccessibilityService : AccessibilityService() {
    
    companion object {
        private const val TAG = "MagnificationService"
        var instance: MagnificationAccessibilityService? = null
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = serviceInfo
        info.flags = info.flags or AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE
        serviceInfo = info
        
        Log.d(TAG, "Magnification service connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    fun performMagnification(x: Int, y: Int, scale: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                magnificationController.setScale(scale, true)
                magnificationController.setCenter(x.toFloat(), y.toFloat(), true)
                Toast.makeText(this, "확대 모드가 활성화되었습니다.", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e(TAG, "Error performing magnification: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun clearMagnification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                magnificationController.reset(true)
                Toast.makeText(this, "확대 모드가 비활성화되었습니다.", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e(TAG, "Error clearing magnification: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }
}
