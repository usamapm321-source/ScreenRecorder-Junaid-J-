package com.example.screenrecorder.Utils.CustomViews

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.withStyledAttributes
import com.example.screenrecorder.R
import kotlin.math.min

class CircularGradientProgressBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var progress = 0f // 0–100
    private var strokeWidth = dpToPx(10f)
    private var backgroundColor = 0xFFE0E0E0.toInt()

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }

    private val arcRect = RectF()

    init {
        context.withStyledAttributes(attrs, R.styleable.CircularGradientProgressBar) {
            progress = getFloat(
                R.styleable.CircularGradientProgressBar_cpb_progress,
                0f
            )
            strokeWidth = getDimension(
                R.styleable.CircularGradientProgressBar_cpb_strokeWidth,
                strokeWidth
            )
            backgroundColor = getColor(
                R.styleable.CircularGradientProgressBar_cpb_backgroundColor,
                backgroundColor
            )
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        val size = min(w, h)
        val padding = strokeWidth / 2

        arcRect.set(
            padding,
            padding,
            size - padding,
            size - padding
        )

        progressPaint.strokeWidth = strokeWidth
        backgroundPaint.strokeWidth = strokeWidth
        backgroundPaint.color = backgroundColor

        progressPaint.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(
                0xFFFF8E00.toInt(),
                0xFFFFB700.toInt()
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Background circle
        canvas.drawArc(
            arcRect,
            0f,
            360f,
            false,
            backgroundPaint
        )

        // Progress arc (start from top)
        val sweepAngle = (progress / 100f) * 360f
        canvas.drawArc(
            arcRect,
            -90f,
            sweepAngle,
            false,
            progressPaint
        )
    }

    fun setProgress(percent: Float) {
        progress = percent.coerceIn(0f, 100f)
        invalidate()
    }

    fun setStrokeWidthDp(dp: Float) {
        strokeWidth = dpToPx(dp)
        requestLayout()
        invalidate()
    }

    fun setBackgroundColorInt(color: Int) {
        backgroundColor = color
        backgroundPaint.color = color
        invalidate()
    }

    private fun dpToPx(dp: Float): Float {
        return dp * resources.displayMetrics.density
    }
}