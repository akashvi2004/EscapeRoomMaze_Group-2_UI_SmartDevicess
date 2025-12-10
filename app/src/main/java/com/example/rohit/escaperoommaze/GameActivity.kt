package com.example.rohit.escaperoommaze

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class GameActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MazeGameScreen()
        }
    }
}

@Composable
fun MazeGameScreen() {

    val rows = 10
    val cols = 10

    var level by remember { mutableStateOf(1) }

    var maze by remember {
        mutableStateOf(MazeGenerator(rows, cols).generate())
    }

    var playerX by remember { mutableStateOf(0) }
    var playerY by remember { mutableStateOf(0) }

    val exitX = cols - 1
    val exitY = rows - 1

    var won by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0E8FF)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Level: $level", fontSize = 22.sp)
        Text(text = "Reach the green dot", fontSize = 18.sp)

        Spacer(Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .size(300.dp)
                .background(Color.DarkGray)
        ) {
            val cellSize = size.width / cols

            // Draw walls
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (!maze[r][c]) {
                        drawRect(
                            color = Color.White,
                            topLeft = Offset(
                                c * cellSize,
                                r * cellSize
                            ),
                            size = Size(cellSize, cellSize),
                            style = Stroke(width = 4f)
                        )
                    }
                }
            }

            // Exit
            drawCircle(
                color = Color.Green,
                radius = cellSize / 3,
                center = Offset(
                    exitX * cellSize + cellSize / 2,
                    exitY * cellSize + cellSize / 2
                )
            )

            // Player
            drawCircle(
                color = Color.Blue,
                radius = cellSize / 3,
                center = Offset(
                    playerX * cellSize + cellSize / 2,
                    playerY * cellSize + cellSize / 2
                )
            )
        }

        Spacer(Modifier.height(20.dp))

        if (!won) {
            MovementButtons { dx, dy ->
                val nextX = playerX + dx
                val nextY = playerY + dy

                if (nextX in 0 until cols &&
                    nextY in 0 until rows &&
                    maze[nextY][nextX]
                ) {
                    playerX = nextX
                    playerY = nextY

                    if (playerX == exitX && playerY == exitY) {
                        won = true
                        level++
                    }
                }
            }
        } else {
            Text("You Escaped!", fontSize = 26.sp, color = Color.Green)
            Spacer(Modifier.height(10.dp))
            Button(onClick = {
                maze = MazeGenerator(rows, cols).generate()
                playerX = 0
                playerY = 0
                won = false
            }) {
                Text("Next Level")
            }
        }
    }
}

@Composable
fun MovementButtons(onMove: (dx: Int, dy: Int) -> Unit) {

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Button(onClick = { onMove(0, -1) }) {
            Text(text = "Up")
        }

        Row {
            Button(onClick = { onMove(-1, 0) }) {
                Text(text = "Left")
            }

            Spacer(modifier = Modifier.width(20.dp))

            Button(onClick = { onMove(1, 0) }) {
                Text(text = "Right")
            }
        }

        Button(onClick = { onMove(0, 1) }) {
            Text(text = "Down")
        }
    }
}
