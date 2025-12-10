package com.example.rohit.escaperoommaze

import kotlin.random.Random

class MazeGenerator(private val rows: Int, private val cols: Int) {

    private val maze = Array(rows) { BooleanArray(cols) { false } }
    private val visited = Array(rows) { BooleanArray(cols) { false } }

    fun generate(): Array<BooleanArray> {
        carve(0, 0)

        // Ensure exit reachable
        maze[rows - 1][cols - 1] = true
        if (rows > 1) maze[rows - 2][cols - 1] = true
        if (cols > 1) maze[rows - 1][cols - 2] = true

        return maze
    }

    private fun carve(r: Int, c: Int) {
        visited[r][c] = true
        maze[r][c] = true

        val directions = mutableListOf(
            Pair(2, 0),
            Pair(-2, 0),
            Pair(0, 2),
            Pair(0, -2)
        )
        directions.shuffle(Random)

        for ((dr, dc) in directions) {
            val nr = r + dr
            val nc = c + dc

            if (nr in 0 until rows &&
                nc in 0 until cols &&
                !visited[nr][nc]
            ) {
                // open the cell in between
                maze[r + dr / 2][c + dc / 2] = true
                carve(nr, nc)
            }
        }
    }
}
