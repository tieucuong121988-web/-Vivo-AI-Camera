package com.cameraaiqc.android.core.processing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

/** Editable overlay description. Coordinates and dimensions are normalized to the base image. */
sealed interface OverlayLayer {
    val centerX: Float
    val centerY: Float
    val width: Float
    val height: Float
    val rotationDegrees: Float
    val opacity: Float
    val visible: Boolean
    val zIndex: Int

    data class Image(
        val bitmap: Bitmap,
        override val centerX: Float = 0.5f,
        override val centerY: Float = 0.5f,
        override val width: Float = 0.25f,
        override val height: Float = 0.25f,
        override val rotationDegrees: Float = 0f,
        override val opacity: Float = 1f,
        override val visible: Boolean = true,
        override val zIndex: Int = 0
    ) : OverlayLayer

    data class Text(
        val text: String,
        val color: Int = Color.WHITE,
        val textSize: Float = 0.06f,
        val shadow: Boolean = true,
        override val centerX: Float = 0.5f,
        override val centerY: Float = 0.85f,
        override val width: Float = 0.8f,
        override val height: Float = 0.12f,
        override val rotationDegrees: Float = 0f,
        override val opacity: Float = 1f,
        override val visible: Boolean = true,
        override val zIndex: Int = 0
    ) : OverlayLayer
}

/**
 * Flattens ordered overlay layers onto a new bitmap. The source is never modified.
 * UI editing state should retain the layer list so users can reposition/reorder layers
 * before export; this class is only the deterministic export compositor.
 */
object OverlayComposer {
    fun render(source: Bitmap, layers: List<OverlayLayer>): Bitmap {
        val output = source.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(output)
        layers.asSequence().filter { it.visible }.sortedBy { it.zIndex }.forEach { layer ->
            val cx = layer.centerX.coerceIn(0f, 1f) * source.width
            val cy = layer.centerY.coerceIn(0f, 1f) * source.height
            val w = (layer.width.coerceAtLeast(0f) * source.width).coerceAtLeast(1f)
            val h = (layer.height.coerceAtLeast(0f) * source.height).coerceAtLeast(1f)
            val alpha = (layer.opacity.coerceIn(0f, 1f) * 255).toInt()
            if (alpha == 0) return@forEach

            canvas.save()
            canvas.rotate(layer.rotationDegrees, cx, cy)
            when (layer) {
                is OverlayLayer.Image -> {
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                        this.alpha = alpha
                    }
                    canvas.drawBitmap(layer.bitmap, null, RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f), paint)
                }
                is OverlayLayer.Text -> {
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = layer.color
                        this.alpha = alpha
                        textAlign = Paint.Align.CENTER
                        textSize = (layer.textSize.coerceAtLeast(0.005f) * source.width).coerceAtMost(source.width * 0.5f)
                        if (layer.shadow) setShadowLayer(source.width * 0.004f, 0f, source.width * 0.002f, Color.BLACK)
                    }
                    val baseline = cy - (paint.ascent() + paint.descent()) / 2f
                    canvas.drawText(layer.text, cx, baseline, paint)
                }
            }
            canvas.restore()
        }
        return output
    }
}
