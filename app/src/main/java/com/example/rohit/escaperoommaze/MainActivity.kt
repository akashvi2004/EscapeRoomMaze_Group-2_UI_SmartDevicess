package com.example.rohit.escaperoommaze

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

/**
 * Program Name: MainActivity.kt
 * Author: Vision Baral
 * Last Modified By: Akashvi Chauhan
 * Date Last Modified: 10 December 2025
 *
 * Description:
 * This activity serves as the entry point of the Escape Room Maze application.
 * It displays the main menu screen, allowing the user to either start the game
 * or view the instructions.
 *
 * Revision History:
 * - v1.0: Initial creation with navigation buttons
 * - v1.1: Added intent-based navigation to game and instructions screens
 * -v1.2: Added inline comments and checked for if the logic was okay
 */

class MainActivity : AppCompatActivity() {

    /**
     * Called when the activity is first created.
     * Initializes the user interface and sets up button click listeners
     * for navigating to other application screens.
     *
     * @param savedInstanceState Used to restore previous activity state
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Load the main menu layout
        setContentView(R.layout.activity_main)

        // Reference to the "Start Game" button
        val btnStartGame: Button = findViewById(R.id.btnStartGame)

        // Reference to the "Instructions" button
        val btnInstructions: Button = findViewById(R.id.btnInstructions)

        // Navigate to the GameActivity when Start Game button is clicked
        btnStartGame.setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            startActivity(intent)
        }

        // Navigate to the InstructionsActivity when Instructions button is clicked
        btnInstructions.setOnClickListener {
            val intent = Intent(this, InstructionsActivity::class.java)
            startActivity(intent)
        }
    }
}
