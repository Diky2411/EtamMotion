package com.etamotion.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class WeeklyBarChart @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyle: Int = 0
) : View(context, attrs, defStyle) {

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF2A2A2A.toInt()
    }
    private val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF5A623.toInt()
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF555555.toInt()
        textSize = 28f
        textAlign = Paint.Align.CENTER
    }
    private val activeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF5A623.toInt()
        textSize = 28f
        textAlign = Paint.Align.CENTER
    }

    private val days = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    private var values = listOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
    private var todayIndex = 6

    fun setData(data: List<Double>, today: Int = 6) {
        values = data
        todayIndex = today
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val labelHeight = 36f
        val barAreaH = h - labelHeight
        val maxVal = values.maxOrNull()?.takeIf { it > 0 } ?: 1.0
        val barW = w / (days.size * 2)
        val gap = barW
        val cornerR = 6f

        days.forEachIndexed { i, day ->
            val cx = gap + i * (barW + gap) + barW / 2f
            val barH = (values[i] / maxVal * barAreaH * 0.85f).toFloat().coerceAtLeast(8f)
            val top = barAreaH - barH
            val rect = RectF(cx - barW / 2f, top, cx + barW / 2f, barAreaH)

            val isToday = i == todayIndex
            canvas.drawRoundRect(rect, cornerR, cornerR, if (isToday) activePaint else barPaint)
            canvas.drawText(day, cx, h - 4f, if (isToday) activeTextPaint else textPaint)
        }
    }
}
