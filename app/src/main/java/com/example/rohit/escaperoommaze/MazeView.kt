package com.example.rohit.escaperoommaze

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.hypot
import kotlin.math.min
import kotlin.random.Random

class MazeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // === MAZE RECT ===
    private val mazeRect = RectF()

    // === PLAYER & EXIT ===
    private var playerX = 0f
    private var playerY = 0f
    private var exitX = 0f
    private var exitY = 0f
    private var playerRadius = 0f

    // === WALLS ===
    private val walls = mutableListOf<RectF>()

    // === PAINTS ===
    private val mazeBackgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#444444")
        style = Paint.Style.FILL
    }

    private val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 8f
        style = Paint.Style.STROKE
    }

    private val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLUE
        style = Paint.Style.FILL
    }

    private val exitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GREEN
        style = Paint.Style.FILL
    }

    // === DP HELPER ===
    private fun dp(v: Float) = v * resources.displayMetrics.density

    // === SIZE CHANGED ===
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        val margin = dp(16f)
        val topMargin = dp(32f)

        val size = min(w.toFloat(), h.toFloat() * 0.8f) - margin * 2f

        val left = (w.toFloat() - size) / 2f
        val top = topMargin
        val right = left + size
        val bottom = top + size

        mazeRect.set(left, top, right, bottom)

        playerRadius = dp(8f)

        resetPlayerAndExit()
        generateMazeWalls()
    }

    // === GENERATE WALLS (RANDOM) ===
    private fun generateMazeWalls() {
        walls.clear()

        val cols = 5 + Random.nextInt(3) // 5–7
        val rows = 5 + Random.nextInt(3)

        val cw = mazeRect.width() / cols
        val rh = mazeRect.height() / rows

        for (i in 0 until cols) {
            if (Random.nextBoolean()) {
                walls.add(
                    RectF(
                        mazeRect.left + i * cw,
                        mazeRect.top + rh * Random.nextInt(rows),
                        mazeRect.left + (i + 1) * cw,
                        mazeRect.top + rh * Random.nextInt(rows) + dp(2f)
                    )
                )
            }
        }
        for (j in 0 until rows) {
            if (Random.nextBoolean()) {
                walls.add(
                    RectF(
                        mazeRect.left + cw * Random.nextInt(cols),
                        mazeRect.top + j * rh,
                        mazeRect.left + cw * Random.nextInt(cols) + dp(2f),
                        mazeRect.top + (j + 1) * rh
                    )
                )
            }
        }
        invalidate()
    }

    // === RESET PLAYER & EXIT ===
    private fun resetPlayerAndExit() {
        playerX = mazeRect.left + dp(20f)
        playerY = mazeRect.top + dp(20f)

        exitX = mazeRect.right - dp(20f)
        exitY = mazeRect.bottom - dp(20f)

        invalidate()
    }

    // === CALLED BY GAME ACTIVITY ===
    fun nextLevel() {
        resetPlayerAndExit()
        generateMazeWalls()
        invalidate()
    }

    // === MOVE ===
    fun move(dx: Int, dy: Int) {
        val speed = dp(10f)

        val newX = playerX + dx * speed
        val newY = playerY + dy * speed

        val circle = RectF(
            newX - playerRadius,
            newY - playerRadius,
            newX + playerRadius,
            newY + playerRadius
        )

        for (w in walls) {
            if (RectF.intersects(circle, w)) return
        }

        playerX = newX
        playerY = newY
        invalidate()
    }

    // === EXIT CHECK ===
    fun reachedExit(): Boolean {
        return hypot(playerX - exitX, playerY - exitY) < playerRadius * 2f
    }

    // === DRAW ===
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawRect(mazeRect, mazeBackgroundPaint)

        for (w in walls) {
            canvas.drawRect(w, wallPaint)
        }

        canvas.drawCircle(playerX, playerY, playerRadius, playerPaint)
        canvas.drawCircle(exitX, exitY, playerRadius, exitPaint)
    }
}
