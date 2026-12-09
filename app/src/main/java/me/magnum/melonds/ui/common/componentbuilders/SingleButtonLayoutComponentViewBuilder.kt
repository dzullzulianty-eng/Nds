package me.magnum.melonds.ui.common.componentbuilders

import android.content.Context
import android.view.View
import me.magnum.melonds.domain.model.layout.LayoutComponent
import me.magnum.melonds.ui.common.LayoutComponentViewBuilder
import me.magnum.melonds.ui.common.view.CanvasControlView

class SingleButtonLayoutComponentViewBuilder(private val layoutComponent: LayoutComponent) : LayoutComponentViewBuilder() {
    override fun build(context: Context): View {
        return CanvasControlView(context).apply {
            buttonLabel = getButtonLabel()
            contentDescription = getButtonLabel()
        }
    }

    override fun getAspectRatio() = 1f

    private fun getButtonLabel(): String {
        return when (layoutComponent) {
            LayoutComponent.BUTTON_A -> "A"
            LayoutComponent.BUTTON_B -> "B"
            LayoutComponent.BUTTON_X -> "X"
            LayoutComponent.BUTTON_Y -> "Y"
            LayoutComponent.BUTTON_L -> "L"
            LayoutComponent.BUTTON_R -> "R"
            LayoutComponent.BUTTON_START -> "START"
            LayoutComponent.BUTTON_SELECT -> "SELECT"
            LayoutComponent.BUTTON_HINGE -> "LID"
            LayoutComponent.BUTTON_PAUSE -> "II"
            LayoutComponent.BUTTON_FAST_FORWARD_TOGGLE -> "FF"
            LayoutComponent.BUTTON_TOGGLE_SOFT_INPUT -> "TOUCH"
            LayoutComponent.BUTTON_RESET -> "RESET"
            LayoutComponent.BUTTON_SWAP_SCREENS -> "SWAP"
            LayoutComponent.BUTTON_QUICK_SAVE -> "SAVE"
            LayoutComponent.BUTTON_QUICK_LOAD -> "LOAD"
            LayoutComponent.BUTTON_REWIND -> "REW"
            LayoutComponent.BUTTON_MICROPHONE_TOGGLE -> "MIC"
            else -> "BTN"
        }
    }
}