package com.cameraaiqc.android

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.RectF
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.ColorMatrixColorFilter
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import com.cameraaiqc.android.core.processing.ColorLutProcessor
import com.cameraaiqc.android.core.processing.BeautyProcessor
import com.cameraaiqc.android.core.processing.OverlayComposer
import com.cameraaiqc.android.core.processing.OverlayLayer
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent { AIQCCameraApp() }
    }
}

@Composable
private fun AIQCCameraApp() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isSavingEdit by remember { mutableStateOf(false) }
    var showHome by remember { mutableStateOf(true) }
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var cameraStarted by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var exposureIndex by remember { mutableFloatStateOf(0f) }
    var flashEnabled by remember { mutableStateOf(false) }
    var nightMode by remember { mutableStateOf(false) }
    var exportResolution by remember { mutableStateOf("2048") }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }
    var lens by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var status by remember { mutableStateOf("Camera AIQC · Android") }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var faceAnalysis by remember { mutableStateOf("Đang chờ ảnh để phân tích khuôn mặt") }
    var detectedFaceBounds by remember { mutableStateOf<List<RectF>>(emptyList()) }
    var beautySmoothing by remember { mutableFloatStateOf(0.28f) }
    var beautyBrightening by remember { mutableFloatStateOf(0.08f) }
    var overlayText by remember { mutableStateOf("") }
    var overlayEnabled by remember { mutableStateOf(false) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var selectedPreset by remember { mutableStateOf("Tự nhiên") }
    var lutStrength by remember { mutableFloatStateOf(0.75f) }
    var lutPreview by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(selectedBitmap) {
        val bitmap = selectedBitmap
        if (bitmap == null) {
            detectedFaceBounds = emptyList()
            faceAnalysis = "Đang chờ ảnh để phân tích khuôn mặt"
        } else {
            faceAnalysis = "Đang phân tích khuôn mặt trên thiết bị…"
            val options = FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .build()
            val detector = FaceDetection.getClient(options)
            detector.process(InputImage.fromBitmap(bitmap, 0))
                .addOnSuccessListener { faces ->
                    detectedFaceBounds = faces.map { RectF(it.boundingBox) }
                    faceAnalysis = if (faces.isEmpty()) {
                        "Không phát hiện khuôn mặt · ảnh gốc được giữ nguyên"
                    } else {
                        val smileScores = faces.mapNotNull { it.smilingProbability }
                        val smileText = if (smileScores.isNotEmpty()) {
                            " · chỉ số nụ cười TB ${(smileScores.average() * 100).toInt()}%"
                        } else ""
                        "Phát hiện ${faces.size} khuôn mặt · phân tích cục bộ$smileText"
                    }
                }
                .addOnFailureListener {
                    faceAnalysis = "Chưa thể phân tích khuôn mặt · chỉnh màu vẫn dùng được"
                }
                .addOnCompleteListener { detector.close() }
        }
    }
    LaunchedEffect(selectedBitmap, selectedPreset, lutStrength) {
        val source = selectedBitmap
        if (source == null) {
            lutPreview = null
        } else {
            val look = when (selectedPreset) {
                "Rực rỡ" -> ColorLutProcessor.Look.VIVID
                "Điện ảnh" -> ColorLutProcessor.Look.CINEMATIC
                "Hoàng hôn" -> ColorLutProcessor.Look.GOLDEN_HOUR
                "Teal & Orange" -> ColorLutProcessor.Look.TEAL_ORANGE
                "Hoài cổ" -> ColorLutProcessor.Look.VINTAGE
                "Đen trắng" -> ColorLutProcessor.Look.MONOCHROME
                else -> ColorLutProcessor.Look.NATURAL
            }
            val preview = withContext(Dispatchers.Default) {
                val scale = (1280f / maxOf(source.width, source.height)).coerceAtMost(1f)
                val proxy = if (scale < 1f) Bitmap.createScaledBitmap(source, (source.width * scale).toInt().coerceAtLeast(1), (source.height * scale).toInt().coerceAtLeast(1), true) else source
                val rendered = ColorLutProcessor.apply(proxy, look, lutStrength)
                if (proxy !== source) proxy.recycle()
                rendered
            }
            lutPreview?.takeIf { it !== source }?.recycle()
            lutPreview = preview
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasPermission = it }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { selectedBitmap = BitmapFactory.decodeStream(it) }
                status = if (selectedBitmap != null) "Ảnh đã mở trong Photo Studio" else "Không đọc được ảnh"
                if (selectedBitmap != null) showHome = false
            } catch (_: Exception) { status = "Không thể mở ảnh này" }
        }
    }

    if (showHome) {
        MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFD6B36A), background = Color(0xFF090A0D), surface = Color(0xFF17191F))) {
            AIQCHomeScreen(
                onOpenCamera = { showHome = false },
                onOpenGallery = { galleryLauncher.launch("image/*") }
            )
        }
    } else {
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFD6B36A), background = Color(0xFF090A0D), surface = Color(0xFF17191F))) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF090A0D)) {
            Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_aiqc_mark),
                        contentDescription = "Biểu tượng Camera AIQC",
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("CAMERA AIQC", style = MaterialTheme.typography.titleLarge, color = Color(0xFFE6C77A))
                        Text("AI CAMERA  •  PHOTO STUDIO", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
                    }
                    Text("SMART CAMERA", color = Color(0xFFE6C77A), style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.height(14.dp))
                if (selectedBitmap != null) {
                    val editMatrix = remember(brightness, saturation, contrast) {
                        ColorMatrix().apply {
                            setToSaturation(saturation)
                            for (index in intArrayOf(0, 1, 2, 5, 6, 7, 10, 11, 12)) values[index] *= contrast
                            val offset = (1f - contrast) * 127.5f + brightness * 255f
                            values[4] = offset
                            values[9] = offset
                            values[14] = offset
                        }
                    }
                    Image((lutPreview ?: selectedBitmap!!).asImageBitmap(), contentDescription = "Ảnh đang chỉnh sửa với LUT", modifier = Modifier.weight(1f).fillMaxWidth(), colorFilter = ColorFilter.colorMatrix(editMatrix))
                    Text(faceAnalysis, color = Color(0xFFD6B36A), style = MaterialTheme.typography.bodySmall)
                    Text("Phân tích khuôn mặt chạy trực tiếp trên điện thoại; không tải ảnh lên máy chủ.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Text("Làm đẹp chân dung", color = Color.White, style = MaterialTheme.typography.titleSmall)
                    Text("Làm mịn da", color = Color.White)
                    Slider(value = beautySmoothing, onValueChange = { beautySmoothing = it }, valueRange = 0f..0.65f)
                    Text("Làm sáng nhẹ", color = Color.White)
                    Slider(value = beautyBrightening, onValueChange = { beautyBrightening = it }, valueRange = 0f..0.35f)
                    Text("Chỉnh sửa cục bộ theo vùng khuôn mặt đã phát hiện.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Text("Watermark / chữ trên ảnh", color = Color.White, style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(value = overlayText, onValueChange = { overlayText = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Nhập chữ hoặc watermark") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = overlayEnabled, onCheckedChange = { overlayEnabled = it })
                        Text("Thêm chữ khi xuất ảnh", color = Color.White)
                    }
                    Text("Độ phân giải xuất ảnh", color = Color.White, style = MaterialTheme.typography.titleSmall)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("1280", "2048", "4096").forEach { size ->
                            FilterChip(selected = exportResolution == size, onClick = { exportResolution = size }, label = { Text(when (size) { "2048" -> "2K"; "4096" -> "4K"; else -> "HD" }) })
                        }
                    }
                    Text("Giới hạn cạnh dài; giữ tỷ lệ ảnh và không phóng lớn ảnh gốc.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Text("AIQC 3D LUT · Màu điện ảnh", color = Color.White, style = MaterialTheme.typography.titleSmall)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tự nhiên", "Rực rỡ", "Điện ảnh", "Hoàng hôn", "Teal & Orange", "Hoài cổ", "Đen trắng").forEach { look ->
                            FilterChip(selected = selectedPreset == look, onClick = { selectedPreset = look }, label = { Text(look) })
                        }
                    }
                    Text("Cường độ LUT · ${(lutStrength * 100).toInt()}%", color = Color.White)
                    Slider(value = lutStrength, onValueChange = { lutStrength = it }, valueRange = 0f..1f)
                    Text("0% giữ màu gốc · 100% áp dụng toàn bộ phong cách màu", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Text("Độ sáng", color = Color.White)
                    Slider(value = brightness, onValueChange = { brightness = it }, valueRange = -0.5f..0.5f)
                    Text("Màu sắc", color = Color.White)
                    Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..2f)
                    Text("Độ tương phản", color = Color.White)
                    Slider(value = contrast, onValueChange = { contrast = it }, valueRange = 0.5f..1.5f)
                    Text("Xem trước chỉnh màu trực tiếp · ảnh gốc chưa bị thay đổi", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Button(
                        enabled = !isSavingEdit,
                        onClick = {
                            val source = selectedBitmap
                            if (source == null) {
                                status = "Chưa có ảnh để lưu"
                            } else {
                                isSavingEdit = true
                                status = "Đang xuất ảnh chất lượng cao…"
                                val editBrightness = brightness
                                val editSaturation = saturation
                                val editContrast = contrast
                                val editLook = when (selectedPreset) {
                                    "Rực rỡ" -> ColorLutProcessor.Look.VIVID
                                    "Điện ảnh" -> ColorLutProcessor.Look.CINEMATIC
                                    "Hoàng hôn" -> ColorLutProcessor.Look.GOLDEN_HOUR
                                    "Teal & Orange" -> ColorLutProcessor.Look.TEAL_ORANGE
                                    "Hoài cổ" -> ColorLutProcessor.Look.VINTAGE
                                    "Đen trắng" -> ColorLutProcessor.Look.MONOCHROME
                                    else -> ColorLutProcessor.Look.NATURAL
                                }
                                val editStrength = lutStrength
                                val editResolution = exportResolution.toInt()
                                val editFaceBounds = detectedFaceBounds.map { RectF(it) }
                                val editSmoothing = beautySmoothing
                                val editBrightening = beautyBrightening
                                val editOverlay = overlayText.trim().takeIf { overlayEnabled && it.isNotEmpty() }
                                coroutineScope.launch {
                                    val saved = withContext(Dispatchers.IO) {
                                        saveEditedPhoto(context, source, editBrightness, editSaturation, editContrast, editLook, editStrength, editResolution, editFaceBounds, editSmoothing, editBrightening, editOverlay)
                                    }
                                    isSavingEdit = false
                                    status = if (saved) "Đã lưu ảnh chỉnh sửa vào Pictures/CameraAIQC" else "Không thể lưu ảnh chỉnh sửa"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (isSavingEdit) "Đang xử lý…" else "Lưu ảnh đã chỉnh sửa") }
                    OutlinedButton(onClick = { selectedBitmap = null; brightness = 0f; saturation = 1f; contrast = 1f; selectedPreset = "Tự nhiên" }) { Text("Quay lại camera") }
                } else if (hasPermission) {
                    if (!cameraStarted) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("CAMERA AIQC", color = Color(0xFFE6C77A), style = MaterialTheme.typography.titleLarge)
                                Text("Camera sẽ chỉ khởi động khi anh nhấn nút bên dưới.", color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
                                Button(onClick = { cameraStarted = true }) { Text("Khởi động camera") }
                            }
                        }
                    } else {
                    CameraPreview(
                        lens = lens,
                        nightMode = nightMode,
                        onCaptureReady = { imageCapture = it },
                        onVideoReady = { videoCapture = it },
                        onCameraReady = { activeCamera = it },
                        onError = { status = it },
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    )
                    val currentCamera = activeCamera
                    if (currentCamera != null) {
                        val zoomState = currentCamera.cameraInfo.zoomState.value
                        val minZoom = zoomState?.minZoomRatio ?: 1f
                        val maxZoom = (zoomState?.maxZoomRatio ?: 1f).coerceAtLeast(minZoom)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("ZOOM", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                            Slider(value = zoomRatio.coerceIn(minZoom, maxZoom), onValueChange = {
                                zoomRatio = it
                                currentCamera.cameraControl.setZoomRatio(it)
                            }, valueRange = minZoom..maxZoom, modifier = Modifier.weight(1f))
                            Text(String.format(Locale.US, "%.1fx", zoomRatio), color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                        val exposureRange = currentCamera.cameraInfo.exposureState.exposureCompensationRange
                        val lowerExposure = exposureRange.lower
                        val upperExposure = exposureRange.upper
                        if (lowerExposure < upperExposure) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("EV", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                                Slider(value = exposureIndex.coerceIn(lowerExposure.toFloat(), upperExposure.toFloat()), onValueChange = {
                                    exposureIndex = it
                                    currentCamera.cameraControl.setExposureCompensationIndex(it.toInt())
                                }, valueRange = lowerExposure.toFloat()..upperExposure.toFloat(), modifier = Modifier.weight(1f))
                                Text(String.format(Locale.US, "%+.0f", exposureIndex), color = Color.White, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = flashEnabled, onClick = {
                                flashEnabled = !flashEnabled
                                imageCapture?.flashMode = if (flashEnabled) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
                            }, label = { Text(if (flashEnabled) "Đèn flash bật" else "Đèn flash tắt") })
                            FilterChip(selected = nightMode, onClick = {
                                nightMode = !nightMode
                                status = if (nightMode) "Ưu tiên chất lượng chụp thiếu sáng · không phải ghép đa khung" else "Đã tắt ưu tiên chụp thiếu sáng"
                            }, label = { Text(if (nightMode) "Đêm: bật" else "Chụp đêm") })
                        }
                    }
                    }
                } else {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) { Text("Cho phép truy cập camera") }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(status, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { galleryLauncher.launch("image/*") }) { Icon(Icons.Default.PhotoLibrary, "Mở thư viện", tint = Color.White) }
                    FilledIconButton(onClick = {
                        val capture = imageCapture
                        if (capture == null) { status = "Camera chưa sẵn sàng"; return@FilledIconButton }
                        val name = "AIQC_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".jpg"
                        val values = ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                            if (Build.VERSION.SDK_INT >= 29) put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraAIQC")
                        }
                        val options = ImageCapture.OutputFileOptions.Builder(context.contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values).build()
                        capture.takePicture(options, ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(output: ImageCapture.OutputFileResults) { status = "Đã lưu ảnh vào Pictures/CameraAIQC" }
                            override fun onError(exception: ImageCaptureException) { status = "Lỗi chụp ảnh: ${exception.message ?: "không xác định"}" }
                        })
                    }, modifier = Modifier.size(76.dp), shape = CircleShape, colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFD6B36A))) {
                        Icon(Icons.Default.CameraAlt, "Chụp ảnh", tint = Color.Black, modifier = Modifier.size(34.dp))
                    }
                    FilledTonalButton(onClick = {
                        val current = activeRecording
                        if (current != null) current.stop() else {
                            val capture = videoCapture
                            if (capture == null) { status = "Chế độ video chưa sẵn sàng"; return@FilledTonalButton }
                            val name = "AIQC_VIDEO_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".mp4"
                            val values = ContentValues().apply {
                                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                                put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
                                if (Build.VERSION.SDK_INT >= 29) put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/CameraAIQC")
                            }
                            val output = MediaStoreOutputOptions.Builder(context.contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI).setContentValues(values).build()
                            val started = capture.output.prepareRecording(context, output).start(ContextCompat.getMainExecutor(context)) { event ->
                                when (event) {
                                    is VideoRecordEvent.Start -> status = "Đang quay video · tối đa 60 giây"
                                    is VideoRecordEvent.Finalize -> { activeRecording = null; status = if (event.hasError()) "Lỗi lưu video: ${event.error}" else "Đã lưu video vào Movies/CameraAIQC" }
                                }
                            }
                            activeRecording = started
                            Handler(Looper.getMainLooper()).postDelayed({ if (activeRecording === started) started.stop() }, 60_000L)
                        }
                    }) { Text(if (activeRecording == null) "● Video" else "■ Dừng") }
                    IconButton(onClick = { lens = if (lens == CameraSelector.LENS_FACING_BACK) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK }) {
                        Icon(Icons.Default.FlipCameraAndroid, "Đổi camera", tint = Color.White)
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun AIQCHomeScreen(onOpenCamera: () -> Unit, onOpenGallery: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = Color(0xFF090A0D)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_aiqc_mark),
                contentDescription = "Camera AIQC",
                modifier = Modifier.size(104.dp)
            )
            Spacer(Modifier.height(18.dp))
            Text("CAMERA AIQC", color = Color(0xFFE6C77A), style = MaterialTheme.typography.headlineMedium)
            Text("AI CAMERA  •  PHOTO STUDIO", color = Color.LightGray, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(42.dp))
            Button(onClick = onOpenCamera, modifier = Modifier.fillMaxWidth().height(58.dp)) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("MỞ CAMERA", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(14.dp))
            OutlinedButton(onClick = onOpenGallery, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("PHOTO STUDIO")
            }
            Spacer(Modifier.height(26.dp))
            Text(
                "Camera chỉ xin quyền và khởi động khi anh chọn Mở Camera. Ảnh được lưu trên thiết bị.",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(24.dp))
            Text("CAMERA AIQC  •  ANDROID", color = Color(0xFF8D794D), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun CameraPreview(
    lens: Int,
    nightMode: Boolean,
    onCaptureReady: (ImageCapture?) -> Unit,
    onVideoReady: (VideoCapture<Recorder>?) -> Unit,
    onCameraReady: (Camera?) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var previewView by remember { mutableStateOf<PreviewView?>(null) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                previewView = this
            }
        },
        update = { view ->
            if (previewView !== view) previewView = view
        }
    )

    DisposableEffect(previewView, lens, nightMode, lifecycleOwner) {
        val view = previewView
        if (view == null) {
            onDispose { }
        } else {
            var disposed = false
            var boundProvider: ProcessCameraProvider? = null
            var boundPreview: Preview? = null
            var boundCapture: ImageCapture? = null
            var boundVideo: VideoCapture<Recorder>? = null
            val providerFuture = ProcessCameraProvider.getInstance(context)

            providerFuture.addListener({
                if (disposed) return@addListener
                try {
                    val provider = providerFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = view.surfaceProvider
                    }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(
                            if (nightMode) ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
                            else ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
                        )
                        .build()
                    val recorder = Recorder.Builder()
                        .setQualitySelector(QualitySelector.from(Quality.HD))
                        .build()
                    val video = VideoCapture.withOutput(recorder)
                    val selector = CameraSelector.Builder()
                        .requireLensFacing(lens)
                        .build()

                    provider.unbindAll()
                    val camera = provider.bindToLifecycle(
                        lifecycleOwner, selector, preview, capture, video
                    )
                    if (disposed) {
                        provider.unbind(preview, capture, video)
                    } else {
                        boundProvider = provider
                        boundPreview = preview
                        boundCapture = capture
                        boundVideo = video
                        onCaptureReady(capture)
                        onVideoReady(video)
                        onCameraReady(camera)
                    }
                } catch (exception: Exception) {
                    if (!disposed) {
                        onError("Không thể khởi tạo camera: ${exception.message ?: "thiết bị không hỗ trợ"}")
                    }
                }
            }, ContextCompat.getMainExecutor(context))

            onDispose {
                disposed = true
                val provider = boundProvider
                val preview = boundPreview
                val capture = boundCapture
                val video = boundVideo
                if (provider != null && preview != null && capture != null && video != null) {
                    try {
                        provider.unbind(preview, capture, video)
                    } catch (_: Exception) {
                        // The lifecycle may already have released the use cases.
                    }
                }
                onCaptureReady(null)
                onVideoReady(null)
                onCameraReady(null)
            }
        }
    }
}


private fun saveEditedPhoto(context: android.content.Context, source: Bitmap, brightness: Float, saturation: Float, contrast: Float, look: ColorLutProcessor.Look, strength: Float, maxLongEdge: Int, faceBounds: List<RectF>, smoothing: Float, brightening: Float, overlayText: String?): Boolean {
    val retouched = try {
        if (faceBounds.isNotEmpty() && (smoothing > 0f || brightening > 0f)) BeautyProcessor.retouch(source, faceBounds, smoothing, brightening) else source.copy(Bitmap.Config.ARGB_8888, true)
    } catch (_: Exception) { return false }
    val composited = try {
        if (!overlayText.isNullOrBlank()) OverlayComposer.render(retouched, listOf(OverlayLayer.Text(text = overlayText, centerX = 0.5f, centerY = 0.9f, width = 0.9f, height = 0.1f, textSize = 0.045f, shadow = true, zIndex = 1))) else retouched
    } catch (_: Exception) { if (retouched !== source) retouched.recycle(); return false }
    val scale = (maxLongEdge.toFloat() / maxOf(source.width, source.height)).coerceAtMost(1f)
    val outWidth = (source.width * scale).toInt().coerceAtLeast(1)
    val outHeight = (source.height * scale).toInt().coerceAtLeast(1)

    val graded = try { ColorLutProcessor.apply(composited, look, strength) } catch (_: Exception) { if (composited !== retouched) composited.recycle(); if (retouched !== source) retouched.recycle(); return false }
    val output = try { Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888) } catch (_: Exception) { graded.recycle(); if (composited !== retouched) composited.recycle(); if (retouched !== source) retouched.recycle(); return false }
    val matrix = android.graphics.ColorMatrix().apply { setSaturation(saturation) }
    val values = matrix.array.copyOf()
    for (index in intArrayOf(0, 1, 2, 5, 6, 7, 10, 11, 12)) values[index] *= contrast
    val offset = (1f - contrast) * 127.5f + brightness * 255f
    values[4] = offset
    values[9] = offset
    values[14] = offset
    matrix.set(values)
    val canvas = Canvas(output)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = ColorMatrixColorFilter(matrix)
    }
    canvas.drawBitmap(graded, null, android.graphics.Rect(0, 0, outWidth, outHeight), paint)
    val name = "AIQC_EDIT_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".jpg"
    val valuesToSave = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, name)
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= 29) put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraAIQC")
    }
    return try {
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valuesToSave) ?: return false
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            if (!output.compress(Bitmap.CompressFormat.JPEG, 95, stream)) throw IllegalStateException("JPEG encode failed")
        } ?: throw IllegalStateException("Cannot open output stream")
        true
    } catch (_: Exception) { false } finally {
        output.recycle()
        graded.recycle()
        if (composited !== retouched) composited.recycle()
        if (retouched !== source) retouched.recycle()
    }
}
