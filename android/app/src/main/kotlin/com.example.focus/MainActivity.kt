package com.example.focus

import android.content.Intent
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.PopupWindow // 추가된 부분
import android.widget.Toast
import android.widget.LinearLayout // 추가된 부분
import android.widget.ImageView // 추가된 부분
import android.widget.TextView // 추가된 부분
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import android.view.WindowManager.LayoutParams // 추가된 부분
import android.graphics.drawable.ColorDrawable
import android.graphics.Color



class MainActivity : FlutterActivity() {
    private val CHANNEL = "com.example.focus/overlay"
    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: View
    private var initialTouchX: Float = 0f
    private var initialTouchY: Float = 0f
    private var initialParamsX: Int = 0
    private var initialParamsY: Int = 0
    private val REQUEST_OVERLAY_PERMISSION = 1

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL).setMethodCallHandler { call, result ->
            when (call.method) {
                "createOverlay" -> {
                    checkOverlayPermission()
                    result.success(null)
                }
                "removeOverlay" -> {
                    removeOverlay()
                    result.success(null)
                }
                else -> {
                    result.notImplemented()
                }
            }
        }
    }

    private fun checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                startActivityForResult(intent, REQUEST_OVERLAY_PERMISSION)
            } else {
                setupOverlay()
            }
        } else {
            setupOverlay()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_OVERLAY_PERMISSION) {
            if (Settings.canDrawOverlays(this)) {
                setupOverlay()
            } else {
                Toast.makeText(this, "오버레이 권한이 필요합니다.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.START
        params.x = 100
        params.y = 100

        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_layout, null)

        // 드래그 기능 추가
        overlayView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    initialParamsX = params.x
                    initialParamsY = params.y
                    return@setOnTouchListener true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialParamsX + (event.rawX - initialTouchX).toInt()
                    params.y = initialParamsY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(overlayView, params)
                    return@setOnTouchListener true
                }
                MotionEvent.ACTION_UP -> {
                    if(Math.abs(event.rawX - initialTouchX) < 10 && Math.abs(event.rawY - initialTouchY) < 10){
                        showOverlayMenu()
                    }
                    return@setOnTouchListener true
                }
            }
            false
        }

        windowManager.addView(overlayView, params)
    }

    private fun showOverlayMenu() {
        val menuLayout = LinearLayout(this)
        menuLayout.orientation = LinearLayout.VERTICAL

        // 메뉴 아이템 리스트
        val menuItems = listOf(
            Pair(R.drawable.ic_menu_mylocation, "화면이동"),
            Pair(R.drawable.ic_menu_mic, "음성검색"),
            Pair(R.drawable.ic_menu_zoom, "확대/축소"),
            Pair(R.drawable.ic_menu_help, "제어"),
            Pair(R.drawable.ic_menu_camera, "OCR")
        )
        val popupWindow = PopupWindow(menuLayout, WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT)

        // 메뉴 아이템을 레이아웃에 추가
        for (item in menuItems) {
            val menuItemView = LayoutInflater.from(this).inflate(R.layout.menu_item, null)
            val iconView = menuItemView.findViewById<ImageView>(R.id.menu_icon)
            val textView = menuItemView.findViewById<TextView>(R.id.menu_text)

            iconView.setImageResource(item.first)
            textView.text = item.second

            // 클릭 이벤트 설정
            menuItemView.setOnClickListener {
                Toast.makeText(this, item.second, Toast.LENGTH_SHORT).show()
                popupWindow.dismiss()
            }

            menuLayout.addView(menuItemView)
        }

        // PopupWindow 생성


        // PopupWindow 배경 설정 (박스 형태)
        popupWindow.setBackgroundDrawable(ColorDrawable(Color.WHITE))
        popupWindow.isOutsideTouchable = true // 외부 터치로 닫기
        popupWindow.isFocusable = true

        // 오버레이 아이콘의 위치를 기준으로 PopupWindow 위치 조정
        val location = IntArray(2)
        overlayView.getLocationOnScreen(location) // 오버레이 뷰의 스크린 위치 가져오기

        // PopupWindow를 오버레이 뷰 바로 아래에 표시
        popupWindow.showAtLocation(overlayView, Gravity.NO_GRAVITY, location[0], location[1] + overlayView.height)

    }

    private fun removeOverlay() {
        if (::overlayView.isInitialized) {
            windowManager.removeView(overlayView)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        removeOverlay()
    }
}
