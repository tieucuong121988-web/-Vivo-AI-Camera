package com.cameraaiqc.android.core.processing

/**
 * Versioned, non-destructive edit description shared by preview and export.
 * Values are normalized and clamped at construction boundaries.
 */
data class EditRecipe(
    val version: Int = CURRENT_VERSION,
    val brightness: Float = 0f,
    val saturation: Float = 1f,
    val contrast: Float = 1f,
    val exposureEv: Float = 0f,
    val temperature: Float = 0f,
    val tint: Float = 0f
) {
    init {
        require(version > 0)
        require(brightness in -1f..1f)
        require(saturation in 0f..2f)
        require(contrast in 0f..2f)
        require(exposureEv in -4f..4f)
        require(temperature in -1f..1f)
        require(tint in -1f..1f)
    }

    companion object {
        const val CURRENT_VERSION = 1
        fun safe(
            brightness: Float = 0f,
            saturation: Float = 1f,
            contrast: Float = 1f,
            exposureEv: Float = 0f,
            temperature: Float = 0f,
            tint: Float = 0f
        ) = EditRecipe(
            brightness = brightness.coerceIn(-1f, 1f),
            saturation = saturation.coerceIn(0f, 2f),
            contrast = contrast.coerceIn(0f, 2f),
            exposureEv = exposureEv.coerceIn(-4f, 4f),
            temperature = temperature.coerceIn(-1f, 1f),
            tint = tint.coerceIn(-1f, 1f)
        )
    }
}
