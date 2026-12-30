package com.cameraaiqc.android

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Matrix
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.provider.MediaStore
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
internal fun LocalPhotoEditor(
    source: Bitmap,
    english: Boolean,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    var brightness by remember(source) { mutableFloatStateOf(0f) }
    var contrast by remember(source) { mutableFloatStateOf(1f) }
    var saturation by remember(source) { mutableFloatStateOf(1f) }
    var warmth by remember(source) { mutableFloatStateOf(0f) }
    var tint by remember(source) { mutableFloatStateOf(0f) }
    var rotation by remember(source) { mutableIntStateOf(0) }
    var mirrored by remember(source) { mutableStateOf(false) }
    var cropRatio by remember(source) { mutableStateOf("FREE") }
    var showOriginal by remember { mutableStateOf(false) }

    val edited = remember(source, brightness, contrast, saturation, warmth, tint, rotation, mirrored, cropRatio) {
        var working = source
        if (cropRatio != "FREE") {
            val ratio = when (cropRatio) { "1:1" -> 1f; "4:5" -> 0.8f; "16:9" -> 16f / 9f; else -> source.width.toFloat() / source.height }
            val sourceRatio = source.width.toFloat() / source.height
            val cropW: Int
            val cropH: Int
            if (sourceRatio > ratio) { cropH = source.height; cropW = (cropH * ratio).toInt().coerceAtLeast(1) }
            else { cropW = source.width; cropH = (cropW / ratio).toInt().coerceAtLeast(1) }
            working = Bitmap.createBitmap(source, (source.width - cropW) / 2, (source.height - cropH) / 2, cropW, cropH)
        }
        val matrixTransform = Matrix().apply {
            if (mirrored) postScale(-1f, 1f, working.width / 2f, working.height / 2f)
            if (rotation != 0) postRotate(rotation.toFloat())
        }
        val transformed = if (mirrored || rotation != 0) Bitmap.createBitmap(working, 0, 0, working.width, working.height, matrixTransform, true) else working
        val output = Bitmap.createBitmap(transformed.width, transformed.height, Bitmap.Config.ARGB_8888)
        val offset = 128f * (1f - contrast) + brightness * 255f
        val colorMatrix = ColorMatrix().apply {
            setSaturation(saturation)
            postConcat(ColorMatrix(floatArrayOf(
                contrast, 0f, 0f, 0f, offset + warmth * 55f,
                0f, contrast, 0f, 0f, offset + tint * 18f,
                0f, 0f, contrast, 0f, offset - warmth * 55f,
                0f, 0f, 0f, 1f, 0f
            )))
        }
        Canvas(output).drawBitmap(transformed, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply { colorFilter = ColorMatrixColorFilter(colorMatrix) })
        if (transformed !== source && transformed !== working && !transformed.isRecycled) transformed.recycle()
        output
    }

    fun reset() {
        brightness = 0f; contrast = 1f; saturation = 1f
        warmth = 0f; tint = 0f; rotation = 0; mirrored = false; cropRatio = "FREE"
    }

    Column(Modifier.fillMaxSize().background(Color(0xFF101114)).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("AIQC PHOTO STUDIO", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text(if (english) "Professional local photo tools" else "Bộ công cụ chỉnh ảnh chuyên sâu", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
            }
            TextButton(onClick = onBack) { Text(if (english) "Close" else "Đóng", color = Color.White) }
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(300.dp).background(Color(0xFF202228)), contentAlignment = Alignment.Center) {
            Image((if (showOriginal) source else edited).asImageBitmap(), "Photo preview", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (english) "Preview" else "Xem trước", color = Color.White)
            TextButton(onClick = { showOriginal = !showOriginal }) { Text(if (showOriginal) (if (english) "Show edit" else "Xem ảnh chỉnh") else (if (english) "Compare original" else "So sánh ảnh gốc"), color = Color(0xFF80CBC4)) }
        }
        Text(if (english) "ONE-TOUCH LOOKS" else "MÀU NHANH", color = Color.White, style = MaterialTheme.typography.labelLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            OutlinedButton(onClick = { reset() }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp)) { Text(if (english) "Natural" else "Gốc") }
            OutlinedButton(onClick = { brightness = 0.04f; contrast = 1.18f; saturation = 1.35f; warmth = 0.08f; tint = 0f }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp)) { Text(if (english) "Vivid" else "Rực rỡ") }
            OutlinedButton(onClick = { brightness = 0f; contrast = 1.12f; saturation = 0f; warmth = 0f; tint = 0f }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp)) { Text(if (english) "Mono" else "Đen trắng") }
            OutlinedButton(onClick = { brightness = 0.03f; contrast = 1.05f; saturation = 0.9f; warmth = 0.18f }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp)) { Text(if (english) "Warm" else "Ấm") }
        }
        Spacer(Modifier.height(8.dp))
        Text(if (english) "CROP RATIO" else "TỶ LỆ CẮT", color = Color.White, style = MaterialTheme.typography.labelLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("FREE", "1:1", "4:5", "16:9").forEach { ratio ->
                FilterChip(selected = cropRatio == ratio, onClick = { cropRatio = ratio }, label = { Text(if (ratio == "FREE") (if (english) "Free" else "Tự do") else ratio) })
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { rotation = (rotation + 270) % 360 }, modifier = Modifier.weight(1f)) { Text(if (english) "Rotate left" else "Xoay trái") }
            OutlinedButton(onClick = { rotation = (rotation + 90) % 360 }, modifier = Modifier.weight(1f)) { Text(if (english) "Rotate right" else "Xoay phải") }
            OutlinedButton(onClick = { mirrored = !mirrored }, modifier = Modifier.weight(1f)) { Text(if (english) "Mirror" else "Lật ảnh") }
        }
        @Composable fun adjustment(label: String, value: Float, range: ClosedFloatingPointRange<Float>, change: (Float) -> Unit) {
            Text(label, color = Color.White, style = MaterialTheme.typography.labelMedium)
            Slider(value, change, valueRange = range)
        }
        adjustment(if (english) "Exposure / Brightness" else "Phơi sáng / Độ sáng", brightness, -0.5f..0.5f) { brightness = it }
        adjustment(if (english) "Contrast" else "Tương phản", contrast, 0.5f..1.8f) { contrast = it }
        adjustment(if (english) "Saturation" else "Độ bão hòa", saturation, 0f..2f) { saturation = it }
        adjustment(if (english) "Warmth" else "Ấm / lạnh", warmth, -1f..1f) { warmth = it }
        adjustment(if (english) "Tint" else "Sắc xanh / hồng", tint, -1f..1f) { tint = it }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { reset(); showOriginal = false }, modifier = Modifier.weight(1f)) { Text(if (english) "Reset" else "Đặt lại") }
            Button(onClick = {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "AIQC_EDIT_" + System.currentTimeMillis() + ".jpg")
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraAIQC")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    val saved = context.contentResolver.openOutputStream(uri)?.use { edited.compress(Bitmap.CompressFormat.JPEG, 96, it) } ?: false
                    if (saved) onSaved()
                }
            }, modifier = Modifier.weight(1f)) { Text(if (english) "Save full quality" else "Lưu ảnh chất lượng cao") }
        }
        Spacer(Modifier.height(12.dp))
    }
}
