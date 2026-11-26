package com.skm.multipdfviewer.utils


import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.cos
import kotlin.math.sin

class HeartBurstView(context: Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var progress = 0f
    private var centerX = 0f
    private var centerY = 0f

    private val particleCount = 12

    private val colors = intArrayOf(
        Color.parseColor("#5425D6"),
        Color.parseColor("#9255FF"),
        Color.parseColor("#C084FC"),
        Color.parseColor("#E879F9"),
        Color.WHITE
    )

    private val angles = FloatArray(particleCount) {
        (2 * Math.PI * it / particleCount).toFloat()
    }

    private val sizes = FloatArray(particleCount) {
        //dp(5f + (it % 3) * 2f)
        //0.12f + (it % 3) * 0.035f //mini-heart
        0.35f + (it % 3) * 0.07f
    }

    private val heartPath = Path()

    private var animator: ValueAnimator? = null

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility =
            IMPORTANT_FOR_ACCESSIBILITY_NO

        createHeartPath()
    }

    private fun dp(value: Float): Float {
        return value * resources.displayMetrics.density
    }

    private fun createHeartPath() {

        heartPath.moveTo(0f, dp(7f))

        heartPath.cubicTo(
            dp(-3f), dp(4f),
            dp(-14f), dp(-4f),
            dp(-9f), dp(-12f)
        )

        heartPath.cubicTo(
            dp(-5f), dp(-19f),
            0f, dp(-12f),
            0f, dp(-10f)
        )

        heartPath.cubicTo(
            0f, dp(-12f),
            dp(5f), dp(-19f),
            dp(9f), dp(-12f)
        )

        heartPath.cubicTo(
            dp(14f), dp(-4f),
            dp(3f), dp(4f),
            0f, dp(7f)
        )

        heartPath.close()
    }

    /*fun startBurst(x: Float, y: Float) {

        centerX = x
        centerY = y

        progress = 0f

        animator?.cancel()

        animator = ValueAnimator.ofFloat(0f, 1f).apply {

            duration = 1000

            interpolator = DecelerateInterpolator()

            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }

            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (progress >= 1f) return

        val distance = dp(55f) * progress

        val alpha = ((1f - progress) * 255)
            .toInt()
            .coerceIn(0, 255)

        for (i in 0 until particleCount) {

            val x = centerX + cos(angles[i]) * distance
            val y = centerY + sin(angles[i]) * distance

            val scale = 1f - progress * 0.5f

            canvas.save()

            canvas.translate(x, y)

            canvas.rotate(
                Math.toDegrees(angles[i].toDouble()).toFloat()
            )

            canvas.scale(scale, scale)

            paint.color = colors[i % colors.size]
            paint.alpha = alpha
            paint.style = Paint.Style.FILL

            canvas.drawPath(heartPath, paint)

            canvas.restore()
        }
    }*/

    fun startBurst(x: Float, y: Float) {

        centerX = x
        centerY = y

        progress = 0f

        animator?.cancel()

        animator = ValueAnimator.ofFloat(0f, 1f).apply {

            duration = 1100L

            interpolator = DecelerateInterpolator()

            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }

            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (progress >= 1f) return

        // Smaller and slower particle movement
        val distance = dp(38f) * progress

        // Gradual fade
        val alpha = ((1f - progress) * 255)
            .toInt()
            .coerceIn(0, 255)

        for (i in 0 until particleCount) {

            val x = centerX + cos(angles[i]) * distance
            val y = centerY + sin(angles[i]) * distance

            val scale = sizes[i] * (1f - progress * 0.3f)

            canvas.save()

            canvas.translate(x, y)

            canvas.rotate(
                Math.toDegrees(angles[i].toDouble()).toFloat()
            )

            canvas.scale(scale, scale)

            paint.color = colors[i % colors.size]
            paint.alpha = alpha
            paint.style = Paint.Style.FILL

            canvas.drawPath(heartPath, paint)

            canvas.restore()
        }
    }


    fun cancelAnimation() {
        animator?.cancel()
        animator = null
    }
}
