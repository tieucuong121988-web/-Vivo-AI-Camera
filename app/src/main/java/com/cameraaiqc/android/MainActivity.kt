package com.cameraaiqc.android

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CameraScreen() }
    }
}

@Composable
private fun CameraScreen() {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasPermission = it }
    var lens by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var capture by remember { mutableStateOf<ImageCapture?>(null) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var exposureIndex by remember { mutableIntStateOf(0) }
    var torchEnabled by remember { mutableStateOf(false) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var recording by remember { mutableStateOf<Recording?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var english by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Camera AIQC • Sẵn sàng") }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var editingBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { editingBitmap = BitmapFactory.decodeStream(it) }
                if (editingBitmap == null) status = if (english) "Cannot open image" else "Không mở được ảnh"
            } catch (e: Exception) {
                status = (if (english) "Image error: " else "Lỗi ảnh: ") + (e.message ?: "")
            }
        }
    }
    val executor: Executor = remember { ContextCompat.getMainExecutor(context) }

    val takePhoto: () -> Unit = {
        val current = capture
        if (current == null) {
            status = if (english) "Camera is starting" else "Camera đang khởi động"
        } else {
            val name = "AIQC_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "$name.jpg")
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraAIQC")
            }
            val options = ImageCapture.OutputFileOptions.Builder(context.contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values).build()
            current.takePicture(options, executor, object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    status = if (english) "Photo saved to CameraAIQC album" else "Đã lưu ảnh vào album CameraAIQC"
                    Toast.makeText(context, status, Toast.LENGTH_SHORT).show()
                }
                override fun onError(exception: ImageCaptureException) {
                    status = (if (english) "Capture error: " else "Lỗi chụp ảnh: ") + (exception.message ?: "")
                }
            })
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.lowercase(Locale.ROOT)
        if (!spoken.isNullOrBlank()) {
            when {
                listOf("chụp ảnh", "chụp hình", "take photo", "take a picture").any { spoken.contains(it) } -> takePhoto()
                listOf("bắt đầu quay", "quay video", "start recording", "record video").any { spoken.contains(it) } -> {
                    status = if (english) "Tap the video button to start recording" else "Nhấn nút video để bắt đầu quay"
                }
                else -> status = (if (english) "Voice command received: " else "Đã nhận lệnh giọng nói: ") + spoken
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }
    LaunchedEffect(lens, hasPermission, previewView) {
        val view = previewView ?: return@LaunchedEffect
        if (!hasPermission) return@LaunchedEffect
        try {
            val provider = suspendCancellableCoroutine<ProcessCameraProvider> { continuation ->
                val future = ProcessCameraProvider.getInstance(context)
                future.addListener({ if (continuation.isActive) continuation.resume(future.get()) }, executor)
            }
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
            val image = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
            val recorder = Recorder.Builder().setQualitySelector(QualitySelector.from(Quality.HD)).build()
            val video = VideoCapture.withOutput(recorder)
            provider.unbindAll()
            val boundCamera = provider.bindToLifecycle(activity, CameraSelector.Builder().requireLensFacing(lens).build(), preview, image, video)
            activeCamera = boundCamera
            zoomRatio = 1f
            exposureIndex = 0
            torchEnabled = false
            capture = image
            videoCapture = video
            status = if (english) "Camera ready" else "Camera sẵn sàng"
        } catch (e: Exception) {
            status = (if (english) "Camera error: " else "Lỗi camera: ") + (e.message ?: "")
        }
    }
    if (editingBitmap != null) {
        LocalPhotoEditor(
            source = editingBitmap!!,
            english = english,
            onBack = { editingBitmap = null },
            onSaved = {
                status = if (english) "Edited photo saved" else "Đã lưu ảnh đã chỉnh sửa"
                editingBitmap = null
            }
        )
        return
    }

    if (!hasPermission) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Text(if (english) "Grant camera permission" else "Cấp quyền camera")
            }
        }
        return
    }

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("CAMERA AIQC", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text(status, color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
            }
            IconButton(onClick = { galleryLauncher.launch("image/*") }) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = if (english) "Edit photo" else "Chỉnh sửa ảnh", tint = Color.White)
            }
            TextButton(onClick = { english = !english }) { Text(if (english) "VI" else "EN", color = Color.White) }
            IconButton(onClick = { lens = if (lens == CameraSelector.LENS_FACING_BACK) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK }) {
                Icon(Icons.Default.Cameraswitch, contentDescription = if (english) "Switch camera" else "Đổi camera", tint = Color.White)
            }
        }
        AndroidView(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            factory = { ctx -> PreviewView(ctx).also { previewView = it } }
        )
        val cameraNow = activeCamera
        if (cameraNow != null) {
            Column(Modifier.fillMaxWidth().background(Color(0xFF151515)).padding(horizontal = 14.dp, vertical = 8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (english) "LIVE CONTROLS" else "HIỆU CHỈNH TRƯỚC KHI CHỤP", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (english) "Flash" else "Đèn", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                        Switch(checked = torchEnabled, onCheckedChange = {
                            torchEnabled = it
                            cameraNow.cameraControl.enableTorch(it)
                        })
                    }
                }
                Text((if (english) "Zoom" else "Thu phóng") + "  " + String.format(Locale.US, "%.1fx", zoomRatio), color = Color.White, style = MaterialTheme.typography.labelSmall)
                Slider(value = zoomRatio, onValueChange = {
                    zoomRatio = it
                    cameraNow.cameraControl.setZoomRatio(it)
                }, valueRange = (cameraNow.cameraInfo.zoomState.value?.minZoomRatio ?: 1f)..(cameraNow.cameraInfo.zoomState.value?.maxZoomRatio ?: 4f))
                val exposure = cameraNow.cameraInfo.exposureState
                val minExposure = exposure.exposureCompensationRange.lower
                val maxExposure = exposure.exposureCompensationRange.upper
                Text((if (english) "Exposure" else "Bù sáng") + "  " + exposureIndex.toString(), color = Color.White, style = MaterialTheme.typography.labelSmall)
                Slider(value = exposureIndex.toFloat(), onValueChange = {
                    exposureIndex = it.toInt()
                    cameraNow.cameraControl.setExposureCompensationIndex(exposureIndex)
                }, valueRange = minExposure.toFloat()..maxExposure.toFloat(), enabled = minExposure != maxExposure)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { status = if (english) "Camera mode" else "Chế độ chụp ảnh" }, modifier = Modifier.weight(1f)) {
                Text(if (english) "CAMERA" else "MÁY ẢNH", color = Color.White)
            }
            Button(onClick = { galleryLauncher.launch("image/*") }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (english) "PHOTO STUDIO" else "CHỈNH ẢNH")
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 22.dp, horizontal = 18.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (english) "en-US" else "vi-VN")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, if (english) "Say a camera command" else "Hãy nói yêu cầu của anh")
                }
                try { voiceLauncher.launch(intent) } catch (_: Exception) {
                    Toast.makeText(context, if (english) "Speech recognition unavailable" else "Thiết bị chưa có dịch vụ nhận dạng giọng nói", Toast.LENGTH_SHORT).show()
                }
            }) { Icon(Icons.Default.Mic, contentDescription = "Voice", tint = Color.White) }

            IconButton(onClick = { takePhoto() }, modifier = Modifier.size(72.dp).background(Color.White, CircleShape)) {
                Icon(Icons.Default.CameraAlt, contentDescription = if (english) "Take photo" else "Chụp ảnh", tint = Color.Black, modifier = Modifier.size(32.dp))
            }
            IconButton(onClick = {
                val current = videoCapture
                if (current == null) return@IconButton
                if (isRecording) {
                    recording?.stop()
                    recording = null
                    isRecording = false
                } else {
                    val name = "AIQC_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, "$name.mp4")
                        put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
                        put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/CameraAIQC")
                    }
                    val output = MediaStoreOutputOptions.Builder(context.contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI).setContentValues(values).build()
                    try {
                        recording = current.output.prepareRecording(context, output).start(executor) { event ->
                            if (event is VideoRecordEvent.Finalize) {
                                isRecording = false
                                recording = null
                                status = if (event.hasError()) {
                                    (if (english) "Video error: " else "Lỗi video: ") + event.error
                                } else if (english) "Video saved to CameraAIQC album" else "Đã lưu video vào album CameraAIQC"
                            }
                        }
                        isRecording = true
                        status = if (english) "Recording video…" else "Đang quay video…"
                    } catch (e: Exception) {
                        status = (if (english) "Cannot start video: " else "Không thể quay video: ") + (e.message ?: "")
                    }
                }
            }) {
                Icon(Icons.Default.Videocam, contentDescription = if (english) "Record video" else "Quay video",
                    tint = if (isRecording) Color.Red else Color.White, modifier = Modifier.size(30.dp))
            }
        }
    }
}

