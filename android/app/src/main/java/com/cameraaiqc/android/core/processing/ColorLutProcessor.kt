package com.cameraaiqc.android.core.processing

import android.graphics.Bitmap
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Deterministic 17x17x17 3D color-LUT engine.
 * Presets are authored as transforms into a sampled 3D cube and blended by strength.
 * Source bitmaps are never modified.
 */
object ColorLutProcessor {
    enum class Look { NATURAL, VIVID, CINEMATIC, GOLDEN_HOUR, TEAL_ORANGE, VINTAGE, MONOCHROME }

    private const val SIZE = 17
    private data class Rgb(val r: Float, val g: Float, val b: Float)

    fun apply(source: Bitmap, look: Look, strength: Float): Bitmap {
        if (look == Look.NATURAL || strength <= 0f) return source.copy(Bitmap.Config.ARGB_8888, true)
        val amount = strength.coerceIn(0f, 1f)
        val cube = buildCube(look)
        val result = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        // Row-sized buffers avoid allocating multiple full-resolution IntArrays on large photos.
        val inputRow = IntArray(source.width)
        val outputRow = IntArray(source.width)
        for (y in 0 until source.height) {
            source.getPixels(inputRow, 0, source.width, 0, y, source.width, 1)
            for (x in 0 until source.width) {
                val pixel = inputRow[x]
                val r = ((pixel shr 16) and 255) / 255f
                val g = ((pixel shr 8) and 255) / 255f
                val b = (pixel and 255) / 255f
                val mapped = sample(cube, r, g, b)
                val rr = (mix(r, mapped.r, amount) * 255f).roundToInt().coerceIn(0, 255)
                val gg = (mix(g, mapped.g, amount) * 255f).roundToInt().coerceIn(0, 255)
                val bb = (mix(b, mapped.b, amount) * 255f).roundToInt().coerceIn(0, 255)
                outputRow[x] = (pixel and -0x1000000) or (rr shl 16) or (gg shl 8) or bb
            }
            result.setPixels(outputRow, 0, source.width, 0, y, source.width, 1)
        }
        return result
    }

    private fun buildCube(look: Look): Array<Rgb> {
        val cube = Array(SIZE * SIZE * SIZE) { Rgb(0f, 0f, 0f) }
        for (blue in 0 until SIZE) for (green in 0 until SIZE) for (red in 0 until SIZE) {
            val r = red / (SIZE - 1f)
            val g = green / (SIZE - 1f)
            val b = blue / (SIZE - 1f)
            cube[index(red, green, blue)] = transform(r, g, b, look)
        }
        return cube
    }

    private fun transform(r0: Float, g0: Float, b0: Float, look: Look): Rgb {
        var r = r0
        var g = g0
        var b = b0
        when (look) {
            Look.NATURAL -> Unit
            Look.VIVID -> {
                r = ((r - 0.5f) * 1.12f + 0.5f).coerceIn(0f, 1f)
                g = ((g - 0.5f) * 1.12f + 0.5f).coerceIn(0f, 1f)
                b = ((b - 0.5f) * 1.12f + 0.5f).coerceIn(0f, 1f)
                val luma = 0.2126f * r + 0.7152f * g + 0.0722f * b
                r = (luma + (r - luma) * 1.22f).coerceIn(0f, 1f)
                g = (luma + (g - luma) * 1.22f).coerceIn(0f, 1f)
                b = (luma + (b - luma) * 1.22f).coerceIn(0f, 1f)
            }
            Look.CINEMATIC -> {
                r = (r * 0.94f + 0.035f).coerceIn(0f, 1f)
                g = (g * 0.96f + 0.018f).coerceIn(0f, 1f)
                b = (b * 1.04f + 0.012f).coerceIn(0f, 1f)
                val luma = 0.2126f * r + 0.7152f * g + 0.0722f * b
                r = (luma + (r - luma) * 0.92f).coerceIn(0f, 1f)
                g = (luma + (g - luma) * 0.92f).coerceIn(0f, 1f)
                b = (luma + (b - luma) * 0.92f).coerceIn(0f, 1f)
            }
            Look.GOLDEN_HOUR -> {
                r = (r * 1.08f + 0.035f).coerceIn(0f, 1f)
                g = (g * 1.015f + 0.012f).coerceIn(0f, 1f)
                b = (b * 0.90f).coerceIn(0f, 1f)
            }
            Look.TEAL_ORANGE -> {
                val luma = 0.2126f * r + 0.7152f * g + 0.0722f * b
                val shadow = (1f - luma).coerceIn(0f, 1f)
                r = (r + 0.045f * (1f - shadow)).coerceIn(0f, 1f)
                g = (g - 0.012f * shadow).coerceIn(0f, 1f)
                b = (b + 0.055f * shadow).coerceIn(0f, 1f)
            }
            Look.VINTAGE -> {
                r = (r * 0.88f + 0.10f).coerceIn(0f, 1f)
                g = (g * 0.86f + 0.08f).coerceIn(0f, 1f)
                b = (b * 0.80f + 0.07f).coerceIn(0f, 1f)
            }
            Look.MONOCHROME -> {
                val y = (0.2126f * r + 0.7152f * g + 0.0722f * b).coerceIn(0f, 1f)
                r = y; g = y; b = y
            }
        }
        return Rgb(r, g, b)
    }

    private fun sample(cube: Array<Rgb>, r: Float, g: Float, b: Float): Rgb {
        val x = r.coerceIn(0f, 1f) * (SIZE - 1)
        val y = g.coerceIn(0f, 1f) * (SIZE - 1)
        val z = b.coerceIn(0f, 1f) * (SIZE - 1)
        val x0 = floor(x).toInt(); val y0 = floor(y).toInt(); val z0 = floor(z).toInt()
        val x1 = (x0 + 1).coerceAtMost(SIZE - 1)
        val y1 = (y0 + 1).coerceAtMost(SIZE - 1)
        val z1 = (z0 + 1).coerceAtMost(SIZE - 1)
        val tx = x - x0; val ty = y - y0; val tz = z - z0
        val c00 = lerp(cube[index(x0,y0,z0)], cube[index(x1,y0,z0)], tx)
        val c10 = lerp(cube[index(x0,y1,z0)], cube[index(x1,y1,z0)], tx)
        val c01 = lerp(cube[index(x0,y0,z1)], cube[index(x1,y0,z1)], tx)
        val c11 = lerp(cube[index(x0,y1,z1)], cube[index(x1,y1,z1)], tx)
        return lerp(lerp(c00,c10,ty), lerp(c01,c11,ty), tz)
    }

    private fun index(r: Int, g: Int, b: Int) = (b * SIZE + g) * SIZE + r
    private fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t
    private fun lerp(a: Rgb, b: Rgb, t: Float) = Rgb(mix(a.r,b.r,t), mix(a.g,b.g,t), mix(a.b,b.b,t))
}
