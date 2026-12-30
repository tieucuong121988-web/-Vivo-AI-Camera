package com.cameraaiqc.android.core.processing

/**
 * Stable boundary between camera frames, on-device inference and rendering.
 * Implementations must not retain camera-owned buffers after the frame lease closes.
 */
data class FrameMetadata(
    val timestampNanos: Long,
    val rotationDegrees: Int,
    val width: Int,
    val height: Int,
    val colorSpace: String? = null
)

data class FaceSignal(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val confidence: Float,
    val landmarks: Map<String, Pair<Float, Float>> = emptyMap()
)

data class SegmentationMask(
    val width: Int,
    val height: Int,
    /** Normalized single-channel alpha values, row-major. */
    val alpha: FloatArray
) {
    init {
        require(width > 0 && height > 0)
        require(alpha.size == width * height)
    }
}

sealed interface InferenceResult {
    data class Faces(val items: List<FaceSignal>) : InferenceResult
    data class SubjectMask(val mask: SegmentationMask) : InferenceResult
    data class Failure(val reason: String, val recoverable: Boolean = true) : InferenceResult
}

enum class AiTask { FACE_ANALYSIS, SUBJECT_SEGMENTATION, PORTRAIT_RETOUCH, IMAGE_RESTORATION }

data class DeviceBudget(
    val availableMemoryBytes: Long,
    val isThermalConstrained: Boolean,
    val hasAccelerator: Boolean
)

interface AiInferenceAdapter {
    val task: AiTask
    suspend fun isAvailable(budget: DeviceBudget): Boolean
    suspend fun run(input: InferenceInput): InferenceResult
}

data class InferenceInput(
    val imageWidth: Int,
    val imageHeight: Int,
    val rotationDegrees: Int,
    /** Adapter-owned immutable pixel representation; never a camera ImageProxy. */
    val pixels: Any
)

interface AiTaskRouter {
    suspend fun execute(task: AiTask, input: InferenceInput, budget: DeviceBudget): InferenceResult
}

/** Renderer consumes deterministic recipe values plus optional validated AI signals. */
interface PhotoRenderer {
    suspend fun render(
        source: Any,
        recipe: EditRecipe,
        signals: List<InferenceResult> = emptyList()
    ): Any
}
