package com.example.focus

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.media.ImageReader
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import android.widget.SeekBar
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.content.pm.PackageManager
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.inputmethod.InputMethodManager
import android.view.inputmethod.InputConnection
import android.content.ClipData
import android.content.ClipboardManager
import android.view.KeyEvent
import android.os.SystemClock
import android.view.accessibility.AccessibilityManager

class MainActivity : FlutterActivity() {
    private val CHANNEL = "com.example.focus/overlay"
    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: View
    private lateinit var selectionView: View
    private var selectionBox: View? = null
    private var initialTouchX: Float = 0f
    private var initialTouchY: Float = 0f
    private var initialParamsX: Int = 0
    private var initialParamsY: Int = 0
    private val REQUEST_OVERLAY_PERMISSION = 1
    private lateinit var mediaProjectionManager: MediaProjectionManager
    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var contrastOverlayView: View? = null
    private var contrastControlView: View? = null
    private var isContrastMode: Boolean = false
    private var RECORD_AUDIO_PERMISSION = 2
    private lateinit var speechRecognizer: SpeechRecognizer
    private var magnifierView: View? = null 
    private var isMagnifierMode: Boolean = false
    private var magnificationScale: Float = 2.0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mediaProjectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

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

    private fun setupOverlay() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.START
        params.x = 100
        params.y = 100

        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_layout, null)

        overlayView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    initialParamsX = params.x
                    initialParamsY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialParamsX + (event.rawX - initialTouchX).toInt()
                    params.y = initialParamsY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(overlayView, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if(Math.abs(event.rawX - initialTouchX) < 10 && Math.abs(event.rawY - initialTouchY) < 10) {
                        showOverlayMenu()
                    }
                    true
                }
                else -> false
            }
        }

        windowManager.addView(overlayView, params)
    }

    private fun showOverlayMenu() {
        val menuLayout = LinearLayout(this)
        menuLayout.orientation = LinearLayout.VERTICAL

        val menuItems = listOf(
            Pair(R.drawable.ic_menu_mylocation, "화면이동"),
            Pair(R.drawable.ic_menu_mic, "음성검색"),
            Pair(R.drawable.ic_menu_zoom, "확대"),
            Pair(R.drawable.ic_menu_help, "제어"),
            Pair(R.drawable.ic_menu_camera, "OCR")
        )

        val popupWindow = PopupWindow(menuLayout, WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT)

        val overlayLocation = IntArray(2)
        overlayView.getLocationOnScreen(overlayLocation)

        for (item in menuItems) {
            val menuItemView = LayoutInflater.from(this).inflate(R.layout.menu_item, null)
            val iconView = menuItemView.findViewById<ImageView>(R.id.menu_icon)
            val textView = menuItemView.findViewById<TextView>(R.id.menu_text)

            iconView.setImageResource(item.first)
            textView.text = item.second

            menuItemView.setOnClickListener {
                when(item.second) {
                    "화면이동" -> {
                        showNavigationSubMenu(popupWindow, overlayLocation[0], overlayLocation[1] + overlayView.height)
                    }
                    "확대" -> {
                        toggleMagnifier()
                        popupWindow.dismiss()
                    }

                    "제어" ->{
                        toggleContrastOverlay()
                        popupWindow.dismiss()
                    }
                    "음성검색" -> {
                        checkAudioPermissionAndStartRecognition()
                        popupWindow.dismiss()
                    }
                    else -> {
                        Toast.makeText(this, item.second, Toast.LENGTH_SHORT).show()
                        popupWindow.dismiss()
                    }
                }
            }

            menuLayout.addView(menuItemView)
        }

        popupWindow.setBackgroundDrawable(ColorDrawable(Color.WHITE))
        popupWindow.isOutsideTouchable = true
        popupWindow.isFocusable = true

        popupWindow.showAtLocation(overlayView, Gravity.NO_GRAVITY, overlayLocation[0], overlayLocation[1] + overlayView.height)
    }

    private fun toggleMagnifier() {
        if (isMagnifierMode) {
            removeMagnifier()
        } else {
            showMagnifier()
        }
        isMagnifierMode = !isMagnifierMode  
    }

    private fun showMagnifier() {
        val params = WindowManager.LayoutParams(
            300,  // 확대경 크기
            300,  // 확대경 크기
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START

        magnifierView = LayoutInflater.from(this).inflate(R.layout.magnifier_layout, null)
        
        var initialX = 0f
        var initialY = 0f
        var initialTouchX = 0f
        var initialTouchY = 0f

        magnifierView?.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x.toFloat()
                    initialY = params.y.toFloat()
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    updateMagnification(params.x + 150, params.y + 150)  // 중심점 기준으로 확대
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = (initialX + (event.rawX - initialTouchX)).toInt()
                    params.y = (initialY + (event.rawY - initialTouchY)).toInt()
                    try {
                        windowManager.updateViewLayout(magnifierView, params)
                        updateMagnification(params.x + 150, params.y + 150)  // 중심점 기준으로 확대
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    true
                }
                else -> false
            }
        }

        try {
            windowManager.addView(magnifierView, params)
            // 초기 위치에서 확대 시작
            updateMagnification(params.x + 150, params.y + 150)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "확대경 생성 실패: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    private fun updateMagnification(x: Int, y: Int) {
        try {
        val service = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        if (service.isEnabled) {
            MagnificationAccessibilityService.instance?.performMagnification(x, y, magnificationScale)
            if (MagnificationAccessibilityService.instance == null) {
                Toast.makeText(
                    this,
                    "Focus 접근성 서비스를 활성화해주세요",
                    Toast.LENGTH_LONG
                ).show()
                showAccessibilitySettings()
            }
        } else {
            showAccessibilitySettings()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(
            this,
            "확대 기능 실행 중 오류가 발생했습니다: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    

    private fun removeMagnifier() {
        try {
            magnifierView?.let {
                if (it.isAttachedToWindow) {
                    windowManager.removeView(it)
                }
            }
            magnifierView = null
            
            // 확대 해제
            val intent = Intent(this, MagnificationAccessibilityService::class.java).apply {
                action = "CLEAR_MAGNIFICATION"
            }
            startService(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showNavigationSubMenu(parentPopup: PopupWindow, x: Int, y: Int) {
        val subMenuLayout = LinearLayout(this)
        subMenuLayout.orientation = LinearLayout.VERTICAL

        val navigationItems = listOf(
            Pair(R.drawable.ic_arrow_back, "뒤로가기"),
            Pair(R.drawable.ic_home, "홈으로")
        )

        val subPopupWindow = PopupWindow(
            subMenuLayout,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        for (item in navigationItems) {
            val menuItemView = LayoutInflater.from(this).inflate(R.layout.menu_item, null)
            val iconView = menuItemView.findViewById<ImageView>(R.id.menu_icon)
            val textView = menuItemView.findViewById<TextView>(R.id.menu_text)

            iconView.setImageResource(item.first)
            textView.text = item.second

            menuItemView.setOnClickListener {
                when(item.second) {
                    "뒤로가기" -> {
                        try {
                            val service = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
                            if (service.isEnabled) {
                                val intent = Intent(this, NavigationAccessibilityService::class.java).apply{
                                    action = "PERFORM_BACK"
                                }
                                startService(intent)
                            } else {
                                showAccessibilitySettings()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this, "뒤로가기 실행 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                    "홈으로" -> {
                        try {
                            // Focus 앱의 메인 화면으로 이동
                            val intent = Intent(this, MainActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(this, "홈 화면 이동 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                subPopupWindow.dismiss()
                parentPopup.dismiss()
            }

            subMenuLayout.addView(menuItemView)
        }

        subPopupWindow.setBackgroundDrawable(ColorDrawable(Color.WHITE))
        subPopupWindow.isOutsideTouchable = true
        subPopupWindow.isFocusable = true

        // 부모 팝업 위치에서 약간 오른쪽으로 이동하여 표시
        subPopupWindow.showAtLocation(
            overlayView,
            Gravity.NO_GRAVITY,
            x + 200, // 오른쪽으로 200픽셀 이동
            y
        )
    }
    // showAccessibilitySettings 함수 추가
    private fun showAccessibilitySettings() {
        val intent = Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        Toast.makeText(
            this,
            "Focus 앱의 접근성 서비스를 활성화해주세요",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun checkAudioPermissionAndStartRecognition() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.RECORD_AUDIO), RECORD_AUDIO_PERMISSION)
            } else {
                startSpeechRecognition()
            }
        } else {
            startSpeechRecognition()
        }
    }

    private fun startSpeechRecognition() {
        try {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
            val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR")

            speechRecognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    Toast.makeText(this@MainActivity, "음성 인식을 시작합니다", Toast.LENGTH_SHORT).show()
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        val text = matches[0]
                        try {
                            // 시스템 클립보드를 통해 텍스트 복사
                            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("speech_text", text)
                            clipboard.setPrimaryClip(clip)

                            Toast.makeText(this@MainActivity, "텍스트가 복사되었습니다: $text", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(this@MainActivity, "텍스트 입력 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }



                override fun onError(error: Int) {
                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "오디오 에러"
                        SpeechRecognizer.ERROR_CLIENT -> "클라이언트 에러"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "권한 없음"
                        SpeechRecognizer.ERROR_NETWORK -> "네트워크 에러"
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "네트워크 타임아웃"
                        SpeechRecognizer.ERROR_NO_MATCH -> "음성을 인식할 수 없습니다"
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "음성 인식기가 바쁨"
                        SpeechRecognizer.ERROR_SERVER -> "서버 에러"
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "음성 입력 시간 초과"
                        else -> "알 수 없는 에러"
                    }
                    Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
                }

                // 필수 구현 메서드들
                override fun onBeginningOfSpeech() {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onRmsChanged(rmsdB: Float) {}
            })

            speechRecognizer.startListening(speechIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "음성 인식 초기화 실패: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // onRequestPermissionsResult 추가
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            RECORD_AUDIO_PERMISSION -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    startSpeechRecognition()
                } else {
                    Toast.makeText(this, "음성 인식을 위해서는 마이크 권한이 필요합니다", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun toggleContrastOverlay() {
        if (isContrastMode) {
            removeContrastOverlay()
        } else {
            showContrastOverlay()
        }
        isContrastMode = !isContrastMode
    }

    private fun showContrastOverlay() {
        try {
            // 이미 오버레이가 존재하는지 확인
            if (contrastOverlayView != null || contrastControlView != null) {
                removeContrastOverlay() // 기존 오버레이 제거
                return
            }

            // 서비스 시작
            val serviceIntent = Intent(this, ContrastOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }

            // 오버레이 파라미터
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            )

            // 컨트롤러 파라미터
            val controlParams = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            )
            controlParams.gravity = Gravity.TOP or Gravity.START

            // 뷰 생성
            val inflater = LayoutInflater.from(this)
            contrastOverlayView = inflater.inflate(R.layout.contrast_overlay_layout, null)
            contrastControlView = inflater.inflate(R.layout.contrast_control_layout, null)

            val overlay = contrastOverlayView?.findViewById<View>(R.id.contrastOverlay)
            val brightnessSeekBar = contrastControlView?.findViewById<SeekBar>(R.id.brightnessSeekBar)
            val colorContrastSeekBar = contrastControlView?.findViewById<SeekBar>(R.id.colorContrastSeekBar)

            // 초기 설정
            overlay?.background?.alpha = 0
            overlay?.setBackgroundColor(Color.BLACK)

            // SeekBar 리스너 설정
            brightnessSeekBar?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                    try {
                        val alpha = ((100 - progress) * 255) / 100
                        overlay?.background?.alpha = alpha
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                override fun onStartTrackingTouch(seekBar: SeekBar) {}
                override fun onStopTrackingTouch(seekBar: SeekBar) {}
            })

            colorContrastSeekBar?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                    try {
                        val hue = (progress * 360) / 100
                        val color = Color.HSVToColor(floatArrayOf(
                            hue.toFloat(),
                            0.3f,
                            0.7f
                        ))
                        overlay?.setBackgroundColor(color)
                        overlay?.background?.alpha = ((100 - (brightnessSeekBar?.progress ?: 0)) * 255) / 100
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                override fun onStartTrackingTouch(seekBar: SeekBar) {}
                override fun onStopTrackingTouch(seekBar: SeekBar) {}
            })

            // 드래그 기능
            var initialX = 0f
            var initialY = 0f
            var initialTouchX = 0f
            var initialTouchY = 0f
            var isDragging = false

            contrastControlView?.setOnTouchListener { view, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        isDragging = true
                        initialX = controlParams.x.toFloat()
                        initialY = controlParams.y.toFloat()
                        initialTouchX = controlParams.x.toFloat()
                        initialTouchY = controlParams.y.toFloat()
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (isDragging) {
                            val deltaX = event.rawX - initialTouchX
                            val deltaY = event.rawY - initialTouchY
                            controlParams.x = (initialX + deltaX).toInt()
                            controlParams.y = (initialY + deltaY).toInt()
                            try {
                                windowManager.updateViewLayout(contrastControlView, controlParams)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        isDragging = false
                        true
                    }
                    else -> false
                }
            }

            try {
                windowManager.addView(contrastOverlayView, params)
                windowManager.addView(contrastControlView, controlParams)
            } catch (e: Exception) {
                e.printStackTrace()
                // 오버레이 뷰 제거
                contrastOverlayView?.let {
                    if (it.isAttachedToWindow) {
                        windowManager.removeView(it)
                    }
                }
                contrastOverlayView = null
                contrastControlView = null
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(
                this,
                "색대비 오버레이 표시 중 오류가 발생했습니다: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun removeContrastOverlay() {
        try {
            contrastOverlayView?.let {
                if (it.isAttachedToWindow) {
                    windowManager.removeView(it)
                }
            }
            contrastControlView?.let {
                if (it.isAttachedToWindow) {
                    windowManager.removeView(it)
                }
            }
            contrastOverlayView = null
            contrastControlView = null
            stopService(Intent(this, ContrastOverlayService::class.java))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_OVERLAY_PERMISSION -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (Settings.canDrawOverlays(this)) {
                        setupOverlay()
                    } else {
                        Toast.makeText(this, "오버레이 권한이 필요합니다.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun removeOverlay() {
        if (::overlayView.isInitialized) {
            try {
                windowManager.removeView(overlayView)
            } catch (e: IllegalArgumentException) {
                // 이미 제거된 뷰에 대한 예외 처리
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            removeOverlay()
            removeMagnifier()
            virtualDisplay?.release()
            imageReader?.close()
            mediaProjection?.let {
                it.stop()
                mediaProjection = null
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
