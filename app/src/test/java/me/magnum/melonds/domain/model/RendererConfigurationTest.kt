package me.magnum.melonds.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class RendererConfigurationTest {

    @Test
    fun upscalingLevelMultipliesTheSelectedThreeDResolution() {
        assertEquals(6, resolveEffectiveRenderScale(VideoRenderer.VULKAN, 3, 2))
        assertEquals(8, resolveEffectiveRenderScale(VideoRenderer.OPENGL, 4, 2))
        assertEquals(16, resolveEffectiveRenderScale(VideoRenderer.COMPUTE, 4, 4))
    }

    @Test
    fun effectiveScaleNeverExceedsSixteenTimes() {
        assertEquals(16, resolveEffectiveRenderScale(VideoRenderer.VULKAN, 12, 4))
        assertEquals(16, resolveEffectiveRenderScale(VideoRenderer.OPENGL, 16, 4))
    }

    @Test
    fun softwareRendererAlwaysUsesNativeResolution() {
        assertEquals(1, resolveEffectiveRenderScale(VideoRenderer.SOFTWARE, 16, 4))
    }

    @Test
    fun invalidStoredValuesAreSafelyClamped() {
        assertEquals(16, resolveEffectiveRenderScale(VideoRenderer.VULKAN, Int.MAX_VALUE, Int.MAX_VALUE))
        assertEquals(1, resolveEffectiveRenderScale(VideoRenderer.VULKAN, Int.MIN_VALUE, Int.MIN_VALUE))
    }
}
