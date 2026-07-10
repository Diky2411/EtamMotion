package com.etamotion.ui

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

class MapRouteView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1E3A1E.toInt()
        strokeWidth = 1.5f
        style = Paint.Style.STROKE
    }
    private val routePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF5A623.toInt()
        strokeWidth = 5f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF5A623.toInt()
    }
    private val dotBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val startDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF5A623.toInt()
    }

    // Route as relative points (0..1 range), will be scaled to view size
    private val routePoints = listOf(
        PointF(0.08f, 0.80f),
        PointF(0.22f, 0.68f),
        PointF(0.34f, 0.60f),
        PointF(0.48f, 0.50f),
        PointF(0.61f, 0.43f),
        PointF(0.74f, 0.38f),
        PointF(0.86f, 0.29f)
    )

    private var progress: Float = 1.0f   // 0..1 → how far along route the dot is
    private var isRunning: Boolean = false

    fun setProgress(p: Float) {
        progress = p.coerceIn(0f, 1f)
        invalidate()
    }

    fun setRunning(running: Boolean) {
        isRunning = running
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        // Draw grid
        val cols = 5; val rows = 4
        for (i in 1 until cols) canvas.drawLine(w * i / cols, 0f, w * i / cols, h, gridPaint)
        for (i in 1 until rows) canvas.drawLine(0f, h * i / rows, w, h * i / rows, gridPaint)

        // Scale route points
        val scaled = routePoints.map { PointF(it.x * w, it.y * h) }

        // Draw route path
        val path = Path()
        scaled.forEachIndexed { i, pt ->
            if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        canvas.drawPath(path, routePaint)

        // Draw start dot
        canvas.drawCircle(scaled.first().x, scaled.first().y, 8f, startDotPaint)

        // Draw animated moving dot
        val idx = ((scaled.size - 1) * progress).toInt().coerceAtMost(scaled.size - 2)
        val frac = ((scaled.size - 1) * progress) - idx
        val dotX = scaled[idx].x + (scaled[idx + 1].x - scaled[idx].x) * frac
        val dotY = scaled[idx].y + (scaled[idx + 1].y - scaled[idx].y) * frac
        canvas.drawCircle(dotX, dotY, 10f, dotPaint)
        canvas.drawCircle(dotX, dotY, 10f, dotBorderPaint)

        // Pulse ring if running
        if (isRunning) {
            val pulsePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x40F5A623.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            canvas.drawCircle(dotX, dotY, 20f, pulsePaint)
        }
    }
}
