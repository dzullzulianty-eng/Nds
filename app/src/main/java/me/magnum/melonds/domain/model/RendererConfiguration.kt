package me.magnum.melonds.domain.model

internal fun resolveThreadedRendering(renderer: VideoRenderer, requested: Boolean): Boolean = when (renderer) {
    VideoRenderer.SOFTWARE -> requested
    VideoRenderer.VULKAN -> true
    VideoRenderer.OPENGL, VideoRenderer.COMPUTE -> false
}

private const val MAX_3D_RENDER_SCALE = 16
private const val MAX_UPSCALING_LEVEL = 4

internal fun resolveEffectiveRenderScale(
    renderer: VideoRenderer,
    internalResolutionScaling: Int,
    upscalingLevel: Int,
): Int {
    if (renderer == VideoRenderer.SOFTWARE) return 1

    val baseScale = internalResolutionScaling.coerceIn(1, MAX_3D_RENDER_SCALE)
    val levelScale = upscalingLevel.coerceIn(1, MAX_UPSCALING_LEVEL)
    return (baseScale * levelScale).coerceAtMost(MAX_3D_RENDER_SCALE)
}

data class RendererConfiguration(
    val renderer: VideoRenderer,
    val videoFiltering: VideoFiltering,
    val threadedRendering: Boolean,
    internal val internalResolutionScaling: Int,
    val rendererDebugToolsEnabled: Boolean,
    val rendererDebugBgObjEnabled: Boolean,
    val rendererDebugLatchTraceEnabled: Boolean,
    val conservativeCoverageEnabled: Boolean,
    val conservativeCoveragePx: Float,
    val conservativeCoverageDepthBias: Float,
    val conservativeCoverageApplyRepeat: Boolean,
    val conservativeCoverageApplyClamp: Boolean,
    val debug3dClearMagenta: Boolean,
    val retroArchShader: RetroArchShaderConfiguration,
    val upscalingLevel: Int = 1,
) {

    val resolutionScaling get() = resolveEffectiveRenderScale(
        renderer = renderer,
        internalResolutionScaling = internalResolutionScaling,
        upscalingLevel = upscalingLevel,
    )
}
