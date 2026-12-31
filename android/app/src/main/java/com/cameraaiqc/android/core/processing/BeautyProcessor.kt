package com.cameraaiqc.android.core.processing

import android.graphics.Bitmap
import android.graphics.RectF
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Lightweight, on-device portrait retouching for Phase 1.
 *
 * This is conventional image processing, not a generative-AI model. Face bounds
 * must come from an on-device detector (for example ML Kit). Only pixels inside
 * a feathered face ellipse are blended, so the background is not intentionally
 * softened. The source bitmap is never modified.
 */
object BeautyProcessor {
    /**
     * @param source full-resolution source image
     * @param faceBounds face rectangles in source-image pixel coordinates
     * @param smoothing 0..1; 0 keeps the original skin, 1 applies the strongest
     *   supported softening
     * @param brightening 0..1; subtle luminance lift limited to the face region
     */
    fun retouch(
        source: Bitmap,
        faceBounds: List<RectF>,
        smoothing: Float = 0.28f,
        brightening: Float = 0.08f
    ): Bitmap {
        val smooth = smoothing.coerceIn(0f, 1f)
        val brighten = brightening.coerceIn(0f, 1f)
        if (faceBounds.isEmpty() || (smooth == 0f && brighten == 0f)) {
            return source.copy(source.config ?: Bitmap.Config.ARGB_8888, true)
        }

        val output = source.copy(Bitmap.Config.ARGB_8888, true)
        val canvasPixels = IntArray(source.width * source.height)
        val resultPixels = IntArray(source.width * source.height)
        source.getPixels(canvasPixels, 0, source.width, 0, 0, source.width, source.height)
        canvasPixels.copyInto(resultPixels)

        faceBounds.forEach { raw ->
            val left = raw.left.toInt().coerceIn(0, source.width - 1)
            val top = raw.top.toInt().coerceIn(0, source.height - 1)
            val right = raw.right.toInt().coerceIn(left + 1, source.width)
            val bottom = raw.bottom.toInt().coerceIn(top + 1, source.height)
            val width = right - left
            val height = bottom - top
            val face = Bitmap.createBitmap(source, left, top, width, height)

            // Downsample/upsample gives a fast, restrained softening pass.
            val scale = if (smooth <= 0f) 1f else (1f - 0.78f * smooth).coerceAtLeast(0.12f)
            val small = Bitmap.createScaledBitmap(
                face,
                max(1, (width * scale).toInt()),
                max(1, (height * scale).toInt()),
                true
            )
            val softened = Bitmap.createScaledBitmap(small, width, height, true)
            val blurredPixels = IntArray(width * height)
            softened.getPixels(blurredPixels, 0, width, 0, 0, width, height)

            val centerX = width / 2f
            val centerY = height / 2f
            val radiusX = max(1f, width * 0.48f)
            val radiusY = max(1f, height * 0.48f)
            for (y in 0 until height) {
                for (x in 0 until width) {
                    val nx = (x - centerX) / radiusX
                    val ny = (y - centerY) / radiusY
                    val distance = sqrt(nx * nx + ny * ny)
                    // Feather the oval edge to avoid a visible retouch boundary.
                    val mask = ((1.04f - distance) / 0.16f).coerceIn(0f, 1f)
                    if (mask <= 0f) continue
                    val index = (top + y) * source.width + left + x
                    val original = canvasPixels[index]
                    val softenedColor = blurredPixels[y * width + x]
                    val amount = smooth * 0.62f * mask
                    val lift = brighten * 22f * mask
                    val red = mix((original shr 16) and 0xff, (softenedColor shr 16) and 0xff, amount)
                    val green = mix((original shr 8) and 0xff, (softenedColor shr 8) and 0xff, amount)
                    val blue = mix(original and 0xff, softenedColor and 0xff, amount)
                    val r = (red + lift).toInt().coerceIn(0, 255)
                    val g = (green + lift).toInt().coerceIn(0, 255)
                    val b = (blue + lift).toInt().coerceIn(0, 255)
                    resultPixels[index] = (original and -0x1000000) or (r shl 16) or (g shl 8) or b
                }
            }
            if (softened !== small) softened.recycle()
            if (small !== face) small.recycle()
            face.recycle()
        }

        output.setPixels(resultPixels, 0, source.width, 0, 0, source.width, source.height)
        return output
    }

    private fun mix(original: Int, softened: Int, amount: Float): Float =
        original + (softened - original) * amount
}
