package com.cameraaiqc.android

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.provider.MediaStore
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
    val edited = remember(source, brightness, contrast, saturation) {
        val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val translate = 128f * (1f - contrast) + brightness * 255f
        val matrix = ColorMatrix().apply {
            setSaturation(saturation)
            postConcat(ColorMatrix(floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )))
        }
        Canvas(output).drawBitmap(source, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(matrix)
        })
        output
    }
    Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (english) "LOCAL PHOTO EDITOR" else "CHỈNH SỬA ẢNH CỤC BỘ", color = Color.White)
            TextButton(onClick = onBack) { Text(if (english) "Back" else "Quay lại", color = Color.White) }
        }
        Image(edited.asImageBitmap(), "Edited photo", Modifier.weight(1f).fillMaxWidth(), contentScale = ContentScale.Fit)
        Text(if (english) "QUICK LOOKS" else "MÀU NHANH", color = Color.White, style = MaterialTheme.typography.labelLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { brightness = 0f; contrast = 1f; saturation = 1f }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text(if (english) "Natural" else "Tự nhiên") }
            OutlinedButton(onClick = { brightness = 0.04f; contrast = 1.18f; saturation = 1.35f }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text(if (english) "Vivid" else "Rực rỡ") }
            OutlinedButton(onClick = { brightness = 0f; contrast = 1.12f; saturation = 0f }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text(if (english) "Mono" else "Đen trắng") }
            OutlinedButton(onClick = { brightness = 0.03f; contrast = 1.05f; saturation = 0.9f }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text(if (english) "Soft" else "Dịu") }
        }
        Text(if (english) "Brightness" else "Độ sáng", color = Color.White)
        Slider(brightness, { brightness = it }, valueRange = -0.5f..0.5f)
        Text(if (english) "Contrast" else "Tương phản", color = Color.White)
        Slider(contrast, { contrast = it }, valueRange = 0.5f..1.8f)
        Text(if (english) "Saturation" else "Độ bão hòa", color = Color.White)
        Slider(saturation, { saturation = it }, valueRange = 0f..2f)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { brightness = 0f; contrast = 1f; saturation = 1f }, modifier = Modifier.weight(1f)) {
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
