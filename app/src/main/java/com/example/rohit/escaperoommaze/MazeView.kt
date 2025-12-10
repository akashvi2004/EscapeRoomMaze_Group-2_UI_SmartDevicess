package com.example.rohit.escaperoommaze

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.hypot
import kotlin.math.min
import kotlin.random.Random

/**
 * Program Name: MazeView.kt
 * Author: Vision Baral
 * Last Modified By: Akashvi Chauhan
 * Date Last Modified: 10 December 2025
 *
 * Description:
 * This custom view is responsible for rendering the maze, player,
 * exit point, and randomly generated walls. It also handles player movement,
 * collision detection, level resets, and drawing logic for each frame.
 *
 * Revision History:
 * - v1.0: Initial maze rendering and player movement
 * - v1.1: Added random wall generation and collision detection
 * - v1.2: Implemented exit detection and level reset logic
 * - v1.3: Added inline documentation and verified rendering behavior
 */

class MazeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Defines the rectangular area in which the maze is drawn
    private val mazeRect = RectF()

    // Player and exit position coordinates
    private var playerX = 0f
    private var playerY = 0f
    private var exitX = 0f
    private var exitY = 0f
    private var playerRadius = 0f

    // List of wall segments used for collision detection
    private val walls = mutableListOf<RectF>()

    // Paint used for maze background rendering
    private val mazeBackgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#444444")
        style = Paint.Style.FILL
    }

    // Paint used for maze walls
    private val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 8f
        style = Paint.Style.STROKE
    }

    // Paint used for rendering the player
    private val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLUE
        style = Paint.Style.FILL
    }

    // Paint used for rendering the exit point
    private val exitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GREEN
        style = Paint.Style.FILL
    }

    /**
     * Converts density-independent pixels (dp) to pixels
     * for consistent rendering across different screen sizes.
     *
     * @param v Value in dp
     * @return Converted pixel value
     */
    private fun dp(v: Float) = v * resources.displayMetrics.density

    /**
     * Called when the view size changes.
     * Initializes maze boundaries, player size, and generates
     * a new maze layout.
     */
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        val margin = dp(16f)
        val topMargin = dp(32f)

        // Ensure the maze remains square and centered
        val size = min(w.toFloat(), h.toFloat() * 0.8f) - margin * 2f

        val left = (w.toFloat() - size) / 2f
        val top = topMargin
        val right = left + size
        val bottom = top + size

        mazeRect.set(left, top, right, bottom)

        // Set player radius relative to screen density
        playerRadius = dp(8f)

        resetPlayerAndExit()
        generateMazeWalls()
    }

    /**
     * Randomly generates wall segments within the maze area.
     * Wall positions vary on each level to increase difficulty.
     */
    private fun generateMazeWalls() {
        walls.clear()

        val cols = 5 + Random.nextInt(3) // 5–7 columns
        val rows = 5 + Random.nextInt(3)

        val cw = mazeRect.width() / cols
        val rh = mazeRect.height() / rows

        // Generate vertical wall segments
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

        // Generate horizontal wall segments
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

    /**
     * Resets the player and exit positions
     * to their default starting locations.
     */
    private fun resetPlayerAndExit() {
        playerX = mazeRect.left + dp(20f)
        playerY = mazeRect.top + dp(20f)

        exitX = mazeRect.right - dp(20f)
        exitY = mazeRect.bottom - dp(20f)

        invalidate()
    }

    /**
     * Called when the player advances to the next level.
     * Regenerates maze walls and resets player state.
     */
    fun nextLevel() {
        resetPlayerAndExit()
        generateMazeWalls()
        invalidate()
    }

    /**
     * Moves the player in the specified direction if no collision is detected.
     *
     * @param dx Horizontal movement direction
     * @param dy Vertical movement direction
     */
    fun move(dx: Int, dy: Int) {
        val speed = dp(10f)

        val newX = playerX + dx * speed
        val newY = playerY + dy * speed

        // Define player hitbox for collision detection
        val circle = RectF(
            newX - playerRadius,
            newY - playerRadius,
            newX + playerRadius,
            newY + playerRadius
        )

        // Prevent movement through maze walls
        for (w in walls) {
            if (RectF.intersects(circle, w)) return
        }

        playerX = newX
        playerY = newY
        invalidate()
    }

    /**
     * Checks if the player has reached the exit point.
     *
     * @return True if exit has been reached, otherwise false
     */
    fun reachedExit(): Boolean {
        return hypot(playerX - exitX, playerY - exitY) < playerRadius * 2f
    }

    /**
     * Handles drawing of the maze, walls, player, and exit onto the canvas.
     *
     * @param canvas Canvas used for rendering graphics
     */
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw maze background
        canvas.drawRect(mazeRect, mazeBackgroundPaint)

        // Draw maze walls
        for (w in walls) {
            canvas.drawRect(w, wallPaint)
        }

        // Draw player and exit point
        canvas.drawCircle(playerX, playerY, playerRadius, playerPaint)
        canvas.drawCircle(exitX, exitY, playerRadius, exitPaint)
    }
}
