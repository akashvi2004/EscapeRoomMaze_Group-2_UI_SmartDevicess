package com.example.rohit.escaperoommaze

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Program Name: GameActivity.kt
 * Author: Vision Baral
 * Last Modified By: Akashvi Chauhan
 * Date Last Modified: 10 December 2025
 *
 * Description:
 * This activity manages the main gameplay logic of the Escape Room Maze application.
 * It handles level progression, countdown timer functionality, player controls,
 * and checks for successful maze completion.
 *
 * Revision History:
 * - v1.0: Initial gameplay screen and maze integration
 * - v1.1: Added countdown timer and level tracking
 * - v1.2: Implemented exit detection and level progression logic
 * - v1.3: Added inline comments and verified gameplay flow
 */

class GameActivity : AppCompatActivity() {

    // Reference to the custom MazeView responsible for rendering and movement
    private lateinit var mazeView: MazeView

    // TextViews used to display the countdown timer and current level
    private lateinit var txtTimer: TextView
    private lateinit var txtLevel: TextView

    // Gameplay state variables
    private var timeLeft = 30            // Time remaining for the current level
    private var level = 1               // Current game level

    // Timer used to control countdown behavior
    private var timer: CountDownTimer? = null

    /**
     * Called when the activity is first created.
     * Initializes game UI components, sets initial values,
     * configures player controls, and starts the countdown timer.
     *
     * @param savedInstanceState Used to restore activity state if recreated
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Load the gameplay layout
        setContentView(R.layout.activity_game)

        // Initialize UI components
        mazeView = findViewById(R.id.mazeView)
        txtTimer = findViewById(R.id.txtTimer)
        txtLevel = findViewById(R.id.txtLevel)

        // Display initial timer and level values
        txtTimer.text = timeLeft.toString()
        txtLevel.text = "Level: $level"

        // Configure movement buttons
        setupControls()

        // Start the level countdown timer
        startTimer()
    }

    /**
     * Starts or restarts the countdown timer for the current level.
     * Updates the timer display every second and ends the game
     * if time runs out.
     */
    private fun startTimer() {
        // Cancel any existing timer to avoid duplication
        timer?.cancel()

        timer = object : CountDownTimer(30000, 1000) {

            // Executed every second
            override fun onTick(ms: Long) {
                timeLeft--
                txtTimer.text = timeLeft.toString()

                // End game if time reaches zero
                if (timeLeft <= 0) {
                    Toast.makeText(this@GameActivity, "Time up!", Toast.LENGTH_LONG).show()
                    finish()
                }
            }

            // No additional action required on timer completion
            override fun onFinish() {}
        }

        // Start the countdown
        timer!!.start()
    }

    /**
     * Sets up directional control buttons that move the player
     * within the maze and check for exit completion after each move.
     */
    private fun setupControls() {

        // Move player upward
        findViewById<Button>(R.id.btnUp).setOnClickListener {
            mazeView.move(0, -1)
            checkExit()
        }

        // Move player downward
        findViewById<Button>(R.id.btnDown).setOnClickListener {
            mazeView.move(0, 1)
            checkExit()
        }

        // Move player left
        findViewById<Button>(R.id.btnLeft).setOnClickListener {
            mazeView.move(-1, 0)
            checkExit()
        }

        // Move player right
        findViewById<Button>(R.id.btnRight).setOnClickListener {
            mazeView.move(1, 0)
            checkExit()
        }
    }

    /**
     * Checks whether the player has reached the maze exit.
     * If successful, the level is incremented, timer reset,
     * and a new maze level is loaded.
     */
    private fun checkExit() {
        if (mazeView.reachedExit()) {

            // Advance to the next level
            level++
            txtLevel.text = "Level: $level"

            // Reset the timer for the new level
            timeLeft = 30
            txtTimer.text = timeLeft.toString()

            // Load next maze layout
            mazeView.nextLevel()

            // Restart countdown timer
            startTimer()

            // Provide feedback to the user
            Toast.makeText(this, "Level $level!", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Called when the activity is being destroyed.
     * Cancels the timer to prevent memory leaks.
     */
    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
