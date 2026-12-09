package me.magnum.melonds.ui.common.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import me.magnum.melonds.domain.model.Input
import kotlin.math.min

/**
 * Hardware-accelerated Canvas drawing for virtual controls.
 *
 * The view deliberately remains a normal Android View: the existing input
 * handlers continue to own hit-testing, multi-touch and haptic feedback.
 */
class CanvasControlView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    enum class Style {
        SINGLE,
        FACE_BUTTONS,
        DPAD,
    }

    var style: Style = Style.SINGLE
        set(value) {
            field = value
            invalidate()
        }

    var buttonLabel: String = "A"
        set(value) {
            field = value
            invalidate()
        }

    var toggleActive: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    private val pressedInputs = mutableSetOf<Input>()
    private val density = resources.displayMetrics.density

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(115, 0, 0, 0)
    }
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.1f)
        color = Color.argb(210, 220, 241, 255)
    }
    private val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
        color = Color.argb(105, 255, 255, 255)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
        setShadowLayer(dp(2f), 0f, dp(1f), Color.argb(180, 0, 0, 0))
    }
    private val path = Path()
    private val rect = RectF()

    init {
        isClickable = false
        isFocusable = false
        contentDescription = "Virtual game control"
    }

    fun setPressedInputs(inputs: Collection<Input>) {
        if (pressedInputs.size == inputs.size && pressedInputs.containsAll(inputs)) return
        pressedInputs.clear()
        pressedInputs.addAll(inputs)
        invalidate()
    }

    private fun dp(value: Float): Float = value * density

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return

        when (style) {
            Style.SINGLE -> drawSingleButton(canvas)
            Style.FACE_BUTTONS -> drawFaceButtons(canvas)
            Style.DPAD -> drawDpad(canvas)
        }
    }

    private fun drawSingleButton(canvas: Canvas) {
        val size = min(width, height).toFloat()
        val radius = size * 0.405f
        val cx = width / 2f
        val cy = height / 2f
        val active = isPressed || toggleActive
        val accent = if (toggleActive) Color.rgb(48, 205, 170) else Color.rgb(75, 174, 238)
        drawRaisedButton(canvas, cx, cy, radius, buttonLabel, active, accent)
    }

    private fun drawFaceButtons(canvas: Canvas) {
        val size = min(width, height).toFloat()
        val cx = width / 2f
        val cy = height / 2f
        val radius = size * 0.185f
        val offset = size * 0.285f

        drawRaisedButton(canvas, cx, cy - offset, radius, "X", Input.X in pressedInputs, Color.rgb(72, 151, 236))
        drawRaisedButton(canvas, cx - offset, cy, radius, "Y", Input.Y in pressedInputs, Color.rgb(67, 194, 153))
        drawRaisedButton(canvas, cx, cy + offset, radius, "B", Input.B in pressedInputs, Color.rgb(235, 115, 93))
        drawRaisedButton(canvas, cx + offset, cy, radius, "A", Input.A in pressedInputs, Color.rgb(231, 177, 70))
    }

    private fun drawDpad(canvas: Canvas) {
        val size = min(width, height).toFloat()
        val cx = width / 2f
        val cy = height / 2f
        val arm = size * 0.275f
        val halfArm = arm * 0.48f
        val reach = size * 0.455f
        val pressedOffset = if (pressedInputs.any { it == Input.UP || it == Input.DOWN || it == Input.LEFT || it == Input.RIGHT }) dp(1f) else 0f

        canvas.drawCircle(cx, cy + dp(4f), size * 0.465f, shadowPaint)
        canvas.drawCircle(cx, cy, size * 0.455f, fillPaint.apply {
            shader = LinearGradient(
                cx, cy - size * 0.45f, cx, cy + size * 0.45f,
                Color.rgb(65, 83, 105), Color.rgb(13, 23, 39), Shader.TileMode.CLAMP
            )
        })
        rimPaint.color = Color.argb(185, 207, 230, 249)
        canvas.drawCircle(cx, cy, size * 0.452f, rimPaint)

        drawDpadArm(canvas, cx, cy, halfArm, reach, Input.UP, "▲", pressedOffset)
        drawDpadArm(canvas, cx, cy, halfArm, reach, Input.RIGHT, "▶", pressedOffset)
        drawDpadArm(canvas, cx, cy, halfArm, reach, Input.DOWN, "▼", pressedOffset)
        drawDpadArm(canvas, cx, cy, halfArm, reach, Input.LEFT, "◀", pressedOffset)

        canvas.drawCircle(cx, cy + pressedOffset, size * 0.105f, shadowPaint)
        fillPaint.shader = LinearGradient(
            cx, cy - size * 0.1f, cx, cy + size * 0.1f,
            Color.rgb(69, 91, 113), Color.rgb(20, 35, 53), Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy - pressedOffset, size * 0.105f, fillPaint)
        rimPaint.color = Color.argb(170, 218, 237, 255)
        canvas.drawCircle(cx, cy - pressedOffset, size * 0.105f, rimPaint)
        fillPaint.shader = null
    }

    private fun drawDpadArm(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        halfArm: Float,
        reach: Float,
        input: Input,
        glyph: String,
        pressedOffset: Float,
    ) {
        val active = input in pressedInputs
        val vertical = input == Input.UP || input == Input.DOWN
        val leftOrUp = input == Input.LEFT || input == Input.UP
        val centerX = if (vertical) cx else if (leftOrUp) cx - (halfArm + reach) / 2f else cx + (halfArm + reach) / 2f
        val centerY = if (!vertical) cy else if (leftOrUp) cy - (halfArm + reach) / 2f else cy + (halfArm + reach) / 2f
        val armRect = if (vertical) {
            RectF(cx - halfArm, if (leftOrUp) cy - reach else cy - halfArm, cx + halfArm, if (leftOrUp) cy + halfArm else cy + reach)
        } else {
            RectF(if (leftOrUp) cx - reach else cx - halfArm, cy - halfArm, if (leftOrUp) cx + halfArm else cx + reach, cy + halfArm)
        }

        val yOffset = pressedOffset + if (active) dp(1f) else 0f
        rect.set(armRect)
        rect.offset(0f, yOffset + dp(2f))
        fillPaint.shader = null
        fillPaint.color = Color.rgb(5, 12, 23)
        canvas.drawRoundRect(rect, dp(9f), dp(9f), fillPaint)

        rect.set(armRect)
        rect.offset(0f, yOffset)
        fillPaint.shader = LinearGradient(
            rect.left, rect.top, rect.left, rect.bottom,
            if (active) Color.rgb(104, 196, 255) else Color.rgb(74, 99, 126),
            if (active) Color.rgb(37, 111, 179) else Color.rgb(23, 42, 63),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, dp(8f), dp(8f), fillPaint)
        rimPaint.color = if (active) Color.WHITE else Color.argb(160, 210, 231, 249)
        canvas.drawRoundRect(rect, dp(8f), dp(8f), rimPaint)

        textPaint.textSize = sizeText(size = min(rect.width(), rect.height()) * 0.37f)
        textPaint.color = if (active) Color.WHITE else Color.rgb(220, 237, 252)
        canvas.drawText(glyph, centerX, centerY - (textPaint.ascent() + textPaint.descent()) / 2f + yOffset, textPaint)
        fillPaint.shader = null
    }

    private fun sizeText(size: Float): Float = size.coerceAtLeast(dp(10f))

    private fun drawRaisedButton(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        label: String,
        pressed: Boolean,
        accent: Int,
    ) {
        val down = if (pressed) dp(1f) else dp(3.5f)
        val bodyY = cy - if (pressed) dp(1.5f) else 0f

        fillPaint.shader = null
        fillPaint.color = Color.argb(150, 0, 0, 0)
        canvas.drawCircle(cx, cy + down + dp(1f), radius * 1.04f, fillPaint)

        fillPaint.shader = LinearGradient(
            cx, bodyY - radius, cx, bodyY + radius,
            if (pressed) Color.rgb(31, 113, 171) else Color.rgb(49, 68, 91),
            if (pressed) Color.rgb(9, 49, 82) else Color.rgb(9, 20, 36),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, bodyY, radius, fillPaint)
        rimPaint.color = if (pressed) Color.WHITE else Color.argb(205, 215, 237, 255)
        canvas.drawCircle(cx, bodyY, radius * 0.96f, rimPaint)

        fillPaint.shader = null
        fillPaint.color = accent
        canvas.drawCircle(cx, bodyY, radius * 0.78f, fillPaint)
        fillPaint.color = if (pressed) Color.rgb(235, 249, 255) else Color.rgb(20, 36, 54)
        canvas.drawCircle(cx, bodyY, radius * 0.70f, detailPaint.apply {
            color = if (pressed) Color.argb(220, 255, 255, 255) else Color.argb(120, 255, 255, 255)
        })

        textPaint.color = Color.WHITE
        val maxText = radius * 1.25f
        textPaint.textSize = (radius * if (label.length > 4) 0.43f else 0.72f).coerceAtLeast(dp(9f))
        while (textPaint.measureText(label) > maxText && textPaint.textSize > dp(8f)) {
            textPaint.textSize -= dp(1f)
        }
        val baseline = bodyY - (textPaint.ascent() + textPaint.descent()) / 2f
        canvas.drawText(label, cx, baseline, textPaint)
        fillPaint.shader = null
    }
}