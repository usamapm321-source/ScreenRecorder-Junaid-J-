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

class GradientProgressBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var progressPercent = 0f

    private var barThickness = dpToPx(8f)
    private var backgroundColor = 0xFFE0E0E0.toInt()

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val rectBackground = RectF()
    private val rectProgress = RectF()

    init {
        context.withStyledAttributes(attrs, R.styleable.GradientProgressBar) {
            barThickness = getDimension(
                R.styleable.GradientProgressBar_gpbThickness,
                barThickness
            )
            backgroundColor = getColor(
                R.styleable.GradientProgressBar_gpbBackgroundColor,
                backgroundColor
            )
            progressPercent = getFloat(
                R.styleable.GradientProgressBar_gpbProgress,
                0f
            )
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        progressPaint.shader = LinearGradient(
            0f, 0f, w.toFloat(), 0f,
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

        val radius = barThickness / 2
        val centerY = height / 2f

        backgroundPaint.color = backgroundColor

        rectBackground.set(
            0f,
            centerY - barThickness / 2,
            width.toFloat(),
            centerY + barThickness / 2
        )

        canvas.drawRoundRect(rectBackground, radius, radius, backgroundPaint)

        val progressWidth = (progressPercent / 100f) * width

        rectProgress.set(
            0f,
            centerY - barThickness / 2,
            progressWidth,
            centerY + barThickness / 2
        )

        canvas.drawRoundRect(rectProgress, radius, radius, progressPaint)
    }

    fun setProgress(percent: Float) {
        progressPercent = percent.coerceIn(0f, 100f)
        invalidate()
    }

    fun setThickness(dp: Float) {
        barThickness = dpToPx(dp)
        invalidate()
    }

    fun setBackgroundColorInt(color: Int) {
        backgroundColor = color
        invalidate()
    }

    private fun dpToPx(dp: Float): Float {
        return dp * resources.displayMetrics.density
    }
}