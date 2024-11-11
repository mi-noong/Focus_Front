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
    private val REQUEST_MEDIA_PROJECTION = 1001
    private lateinit var mediaProjectionManager: MediaProjectionManager
    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private val VIRTUAL_DISPLAY_NAME = "screenshot"
    private var selectedX: Int = 0
    private var selectedY: Int = 0
    private var selectedWidth: Int = 0
    private var selectedHeight: Int = 0
    private var contrastOverlayView: View? = null
    private var contrastControlView: View? = null
    private var isContrastMode: Boolean = false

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

        for (item in menuItems) {
            val menuItemView = LayoutInflater.from(this).inflate(R.layout.menu_item, null)
            val iconView = menuItemView.findViewById<ImageView>(R.id.menu_icon)
            val textView = menuItemView.findViewById<TextView>(R.id.menu_text)

            iconView.setImageResource(item.first)
            textView.text = item.second

            menuItemView.setOnClickListener {
                when(item.second) {
                    "확대" -> {
                        showSelectionOverlay()
                        popupWindow.dismiss()
                    }
                    "제어" ->{
                        toggleContrastOverlay()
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

        val location = IntArray(2)
        overlayView.getLocationOnScreen(location)
        popupWindow.showAtLocation(overlayView, Gravity.NO_GRAVITY, location[0], location[1] + overlayView.height)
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


    private fun showSelectionOverlay() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) 
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY 
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        selectionView = LayoutInflater.from(this).inflate(R.layout.selection_overlay_layout, null)
        selectionBox = selectionView.findViewById(R.id.selectionBox)

        selectionView.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    val location = IntArray(2)
                    selectionBox?.getLocationOnScreen(location)
                    initialParamsX = location[0]
                    initialParamsY = location[1]
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - initialTouchX
                    val dy = event.rawY - initialTouchY
                    selectionBox?.let {
                        it.x = initialParamsX + dx
                        it.y = initialParamsY + dy
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    captureSelectedArea()
                    true
                }
                else -> false
            }
        }

        windowManager.addView(selectionView, params)
    }

    private fun captureSelectedArea() {
        selectionBox?.let { box ->
            val location = IntArray(2)
            box.getLocationOnScreen(location)
            
            selectedX = location[0]
            selectedY = location[1]
            selectedWidth = box.width
            selectedHeight = box.height

            windowManager.removeView(selectionView)
            startScreenCapture()
        }
    }

    private fun startScreenCapture() {
        if (!checkRequiredPermissions()) {
            Toast.makeText(this, "필요한 권한이 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        val serviceIntent = Intent(this, MediaProjectionService::class.java)
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }

        startActivityForResult(
            mediaProjectionManager.createScreenCaptureIntent(),
            REQUEST_MEDIA_PROJECTION
        )
    }

    private fun captureScreen() {
    try {
        val metrics = DisplayMetrics()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display?.getRealMetrics(metrics)
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)
        }

        imageReader = ImageReader.newInstance(
            metrics.widthPixels,
            metrics.heightPixels,
            PixelFormat.RGBA_8888,
            2
        ).apply {
            setOnImageAvailableListener({ reader ->
                try {
                    val image = reader.acquireLatestImage()
                    image?.use { img ->
                        val planes = img.planes
                        val buffer = planes[0].buffer
                        val pixelStride = planes[0].pixelStride
                        val rowStride = planes[0].rowStride
                        val rowPadding = rowStride - pixelStride * metrics.widthPixels

                        val fullBitmap = Bitmap.createBitmap(
                            metrics.widthPixels + rowPadding / pixelStride,
                            metrics.heightPixels,
                            Bitmap.Config.ARGB_8888
                        )   
                        fullBitmap.copyPixelsFromBuffer(buffer)

                        try {
                            // 선택한 영역만 크롭
                            val croppedBitmap = Bitmap.createBitmap(
                                fullBitmap,
                                selectedX,
                                selectedY,
                                selectedWidth,
                                selectedHeight
                            )

                            // 크롭된 이미지를 확대
                            val scaledBitmap = Bitmap.createScaledBitmap(
                                croppedBitmap,
                                500,
                                500,
                                true
                            )

                            runOnUiThread {
                                showZoomOverlay(scaledBitmap)
                            }

                            croppedBitmap.recycle()
                            scaledBitmap.recycle()
                        } finally {
                            fullBitmap.recycle()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            "이미지 처리 중 오류 발생: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } finally {
                    virtualDisplay?.release()
                    virtualDisplay = null
                    imageReader?.close()
                    imageReader = null
                }
            }, Handler(Looper.getMainLooper()))
        }

        val flags = DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR or 
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_PUBLIC

        virtualDisplay = mediaProjection?.createVirtualDisplay(
            VIRTUAL_DISPLAY_NAME,
            metrics.widthPixels,
            metrics.heightPixels,
            metrics.densityDpi,
            flags,
            imageReader?.surface,
            null,
            Handler(Looper.getMainLooper())
        ) ?: throw IllegalStateException("Failed to create virtual display")

    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(
            this,
            "화면 캡처 설정 중 오류가 발생했습니다: ${e.message}",
            Toast.LENGTH_SHORT
        ).show()
    }
}

    private fun showZoomOverlay(zoomBitmap: Bitmap) {
        try {
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) 
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY 
                else WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            )
            params.gravity = Gravity.CENTER

            val zoomView = LayoutInflater.from(this).inflate(R.layout.zoom_overlay_layout, null)
            val zoomImageView = zoomView.findViewById<ImageView>(R.id.zoomImageView)
            zoomImageView.setImageBitmap(zoomBitmap)

            windowManager.addView(zoomView, params)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(
                this,
                "오버레이 표시 중 오류가 발생했습니다: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun checkRequiredPermissions(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return Settings.canDrawOverlays(this)
        }
        return true
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_MEDIA_PROJECTION -> {
                if (resultCode == RESULT_OK && data != null) {
                    if (!checkRequiredPermissions()) {
                        Toast.makeText(this, "필요한 권한이 없습니다.", Toast.LENGTH_SHORT).show()
                        return
                    }

                    val serviceIntent = Intent(this, MediaProjectionService::class.java)
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(serviceIntent)
                    } else {
                        startService(serviceIntent)
                    }

                    Handler(Looper.getMainLooper()).postDelayed({
                        try {
                            mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, data)?.apply {
                                registerCallback(object : MediaProjection.Callback() {
                                    override fun onStop() {
                                        virtualDisplay?.release()
                                        imageReader?.close()
                                        mediaProjection = null
                                    }
                                }, Handler(Looper.getMainLooper()))
                            }
                            captureScreen()
                        } catch (e: Exception) {
                            e.printStackTrace()
                            Toast.makeText(
                                this, 
                                "화면 캡처 설정 실패: ${e.message}", 
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }, 100)
                } else {
                    Toast.makeText(this, "화면 캡처 권한이 필요합니다.", Toast.LENGTH_SHORT).show()
                }
            }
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
            virtualDisplay?.release()
            imageReader?.close()
            mediaProjection?.let {
                it.stop()
                mediaProjection = null
            }
        } catch (e: Exception) {
            // 정리 중 발생하는 예외 처리
        }
    }
}
