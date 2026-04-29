package com.app.lockit.smartlock.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class CountdownView(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val paint: Paint = Paint()
    private val oval: RectF = RectF()
    private var sweepAngle = 360f

    init {
        paint.isAntiAlias = true
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = -0x00a8de
    }

    fun setSweepAngle(angle: Float) {
        sweepAngle = angle
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val padding = paint.strokeWidth / 2
        oval.set(padding, padding, width - padding, height - padding)
        canvas.drawArc(oval, 270f, -sweepAngle, false, paint)
    }
}
