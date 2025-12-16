package com.example.screenrecorder.Utils.CustomViews

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.content.withStyledAttributes
import androidx.viewpager.widget.ViewPager
import androidx.viewpager2.widget.ViewPager2
import com.example.screenrecorder.R

class DotTabLayout @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    companion object {
        private const val FILLED_STYLE = 0
        private const val HOLLOW_STYLE = 1
    }

    private var defaultDotSize = 8f.dpToPx(context)
    private var selectedDotSize = 12f.dpToPx(context)
    private var defaultDotColor = ContextCompat.getColor(context, android.R.color.darker_gray)
    private var selectedDotColor = ContextCompat.getColor(context, android.R.color.holo_blue_dark)
    private var dotSpacing = 8f.dpToPx(context)
    private var dotStyle = FILLED_STYLE
    private var defaultDotStrokeWidth = 1f.dpToPx(context)

    private val dots = mutableListOf<View>()
    private var currentPosition = 0
    private var viewPager: ViewPager? = null
    private var viewPager2: ViewPager2? = null

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        handleAttributes(attrs)
    }

    private fun handleAttributes(attrs: AttributeSet?) {
        attrs?.let {
            context.withStyledAttributes(it, R.styleable.DotTabLayout) {

                defaultDotSize = getDimension(
                    R.styleable.DotTabLayout_defaultDotSize, defaultDotSize
                )
                selectedDotSize = getDimension(
                    R.styleable.DotTabLayout_selectedDotSize, selectedDotSize
                )
                defaultDotColor = getColor(
                    R.styleable.DotTabLayout_defaultDotColor, defaultDotColor
                )
                selectedDotColor = getColor(
                    R.styleable.DotTabLayout_selectedDotColor, selectedDotColor
                )
                dotSpacing = getDimension(
                    R.styleable.DotTabLayout_dotSpacing, dotSpacing
                )
                dotStyle = getInt(
                    R.styleable.DotTabLayout_dotStyle, FILLED_STYLE
                )
                defaultDotStrokeWidth = getDimension(
                    R.styleable.DotTabLayout_defaultDotStrokeWidth, defaultDotStrokeWidth
                )

            }
        }
    }

    fun setViewPager(viewPager: ViewPager) {
        this.viewPager = viewPager
        setupDots(viewPager.adapter?.count ?: 0)
        updateSelectedDot(viewPager.currentItem)
        setupViewPagerListener()
    }

    fun setViewPager2(viewPager2: ViewPager2) {
        this.viewPager2 = viewPager2
        setupDots(viewPager2.adapter?.itemCount ?: 0)
        updateSelectedDot(viewPager2.currentItem)
        setupViewPager2Listener()
    }

    fun setupDots(count: Int) {
        removeAllViews()
        dots.clear()
        currentPosition = 0

        for (i in 0 until count) {
            val dot = createDot()
            dots.add(dot)
            addView(dot)
        }
    }

    private fun createDot(): View {
        return View(context).apply {
            layoutParams = LayoutParams(
                defaultDotSize.toInt(), defaultDotSize.toInt()
            ).apply {
                setMargins(dotSpacing.toInt() / 2, 0, dotSpacing.toInt() / 2, 0)
            }
            setDotAppearance(this, false)
        }
    }

    private fun setDotAppearance(view: View, selected: Boolean) {
        val targetSize = if (selected) selectedDotSize else defaultDotSize
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
        }

        when (dotStyle) {
            HOLLOW_STYLE -> {
                if (selected) {
                    drawable.setColor(selectedDotColor)
                    drawable.setStroke(0, Color.TRANSPARENT)
                } else {
                    drawable.setColor(Color.TRANSPARENT)
                    drawable.setStroke(defaultDotStrokeWidth.toInt(), defaultDotColor)
                }
            }

            else -> drawable.setColor(if (selected) selectedDotColor else defaultDotColor)
        }

        // Animate dot resizing
        val anim = ValueAnimator.ofFloat(view.layoutParams.width.toFloat(), targetSize)
        anim.duration = 150
        anim.addUpdateListener { animator ->
            val newSize = (animator.animatedValue as Float).toInt()
            val layoutParams = view.layoutParams as LayoutParams
            layoutParams.width = newSize
            layoutParams.height = newSize
            view.layoutParams = layoutParams
        }
        anim.start()

        view.background = drawable
    }


    fun updateSelectedDot(position: Int) {
        if (position < 0 || position >= dots.size) return

        // Loop through all dots
        for (i in dots.indices) {
            // Highlight all previous dots (<= position)
            val isSelected = i <= position
            setDotAppearance(dots[i], isSelected)
        }

        currentPosition = position
    }


    private fun setupViewPagerListener() {
        viewPager?.addOnPageChangeListener(object : ViewPager.SimpleOnPageChangeListener() {
            override fun onPageSelected(position: Int) {
                updateSelectedDot(position)
            }
        })
    }

    private fun setupViewPager2Listener() {
        viewPager2?.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateSelectedDot(position)
            }
        })
    }

    // Extension to convert dp to px
    private fun Float.dpToPx(context: Context): Float {
        return this * context.resources.displayMetrics.density
    }

    // Configuration methods
    fun setDotStyle(style: Int) {
        dotStyle = style
        refreshDots()
    }

    fun setDefaultDotStrokeWidth(width: Float) {
        defaultDotStrokeWidth = width
        refreshDots()
    }

    private fun refreshDots() {
        for (i in dots.indices) {
            setDotAppearance(dots[i], i == currentPosition)
        }
    }
}