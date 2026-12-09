package me.magnum.melonds.ui.common.componentbuilders

import android.content.Context
import android.view.View
import me.magnum.melonds.ui.common.LayoutComponentViewBuilder
import me.magnum.melonds.ui.common.view.CanvasControlView

class ButtonsLayoutComponentViewBuilder : LayoutComponentViewBuilder() {
    override fun build(context: Context): View {
        return CanvasControlView(context).apply {
            style = CanvasControlView.Style.FACE_BUTTONS
            contentDescription = "A, B, X and Y game buttons"
        }
    }

    override fun getAspectRatio() = 1f
}