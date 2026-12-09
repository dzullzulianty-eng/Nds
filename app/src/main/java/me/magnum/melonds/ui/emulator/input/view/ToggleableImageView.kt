package me.magnum.melonds.ui.emulator.input.view

import android.content.Context
import android.util.AttributeSet
import me.magnum.melonds.ui.common.view.CanvasControlView

/**
 * Compatibility name retained for the existing input-state observers.
 * Rendering is handled by CanvasControlView instead of bitmap drawables.
 */
class ToggleableImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : CanvasControlView(context, attrs) {

    var enabledDrawable: Int? = null
    var disabledDrawable: Int? = null

    fun setToggleState(enabled: Boolean) {
        toggleActive = enabled
    }
}