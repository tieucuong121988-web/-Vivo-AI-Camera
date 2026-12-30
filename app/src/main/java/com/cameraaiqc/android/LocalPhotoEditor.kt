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
    val edited = remember(source, brightness, contrast, saturation, warmth, tint, rotation) {
        val rotated = if (rotation == 0) source else Bitmap.createBitmap(
            source, 0, 0, source.width, source.height, Matrix().apply { postRotate(rotation.toFloat()) }, true
        )
        val output = Bitmap.createBitmap(rotated.width, rotated.height, Bitmap.Config.ARGB_8888)
        val translate = 128f * (1f - contrast) + brightness * 255f
        val matrix = ColorMatrix().apply {
            setSaturation(saturation)
            postConcat(ColorMatrix(floatArrayOf(
                contrast, 0f, 0f, 0f, translate + warmth * 55f,
                0f, contrast, 0f, 0f, translate + tint * 18f,
                0f, 0f, contrast, 0f, translate - warmth * 55f,
                0f, 0f, 0f, 1f, 0f
            )))
        }
        Canvas(output).drawBitmap(rotated, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(matrix)
        })
        if (rotated !== source && !rotated.isRecycled) rotated.recycle()
        output
    }
    Column(Modifier.fillMaxSize().background(Color.Black).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (english) "LOCAL PHOTO EDITOR" else "CHỈNH SỬA ẢNH CỤC BỘ", color = Color.White)
            TextButton(onClick = onBack) { Text(if (english) "Back" else "Quay lại", color = Color.White) }
        }
        Image(edited.asImageBitmap(), "Edited photo", Modifier.fillMaxWidth().height(300.dp), contentScale = ContentScale.Fit)
        Text(if (english) "QUICK LOOKS" else "MÀU NHANH", color = Color.White, style = MaterialTheme.typography.labelLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { brightness = 0f; contrast = 1f; saturation = 1f; warmth = 0f; tint = 0f; rotation = 0 }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text(if (english) "Natural" else "Tự nhiên") }
            OutlinedButton(onClick = { brightness = 0.04f; contrast = 1.18f; saturation = 1.35f }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text(if (english) "Vivid" else "Rực rỡ") }
            OutlinedButton(onClick = { brightness = 0f; contrast = 1.12f; saturation = 0f }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text(if (english) "Mono" else "Đen trắng") }
            OutlinedButton(onClick = { brightness = 0.03f; contrast = 1.05f; saturation = 0.9f }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text(if (english) "Soft" else "Dịu") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { rotation = (rotation + 270) % 360 }, modifier = Modifier.weight(1f)) { Text(if (english) "Rotate left" else "Xoay trái") }
            OutlinedButton(onClick = { rotation = (rotation + 90) % 360 }, modifier = Modifier.weight(1f)) { Text(if (english) "Rotate right" else "Xoay phải") }
        }
        Text(if (english) "Brightness" else "Độ sáng", color = Color.White)
        Slider(brightness, { brightness = it }, valueRange = -0.5f..0.5f)
        Text(if (english) "Contrast" else "Tương phản", color = Color.White)
        Slider(contrast, { contrast = it }, valueRange = 0.5f..1.8f)
        Text(if (english) "Saturation" else "Độ bão hòa", color = Color.White)
        Slider(saturation, { saturation = it }, valueRange = 0f..2f)
        Text(if (english) "Warmth" else "Ấm / lạnh", color = Color.White)
        Slider(warmth, { warmth = it }, valueRange = -1f..1f)
        Text(if (english) "Tint" else "Sắc xanh / hồng", color = Color.White)
        Slider(tint, { tint = it }, valueRange = -1f..1f)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { brightness = 0f; contrast = 1f; saturation = 1f; warmth = 0f; tint = 0f; rotation = 0 }, modifier = Modifier.weight(1f)) {
                Text(if (english) "Reset" else "Đặt lại")
            }
            Button(onClick = {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "AIQC_EDIT_" + System.currentTimeMillis() + ".jpg")
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraAIQC")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    val saved = context.contentResolver.openOutputStream(uri)?.use {
                        edited.compress(Bitmap.CompressFormat.JPEG, 95, it)
                    } ?: false
                    if (saved) onSaved()
                }
            }, modifier = Modifier.weight(1f)) {
                Text(if (english) "Save copy" else "Lưu ảnh")
            }
        }
    }
}
