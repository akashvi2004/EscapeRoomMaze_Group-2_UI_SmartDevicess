package com.example.rohit.escaperoommaze

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class GameActivity : AppCompatActivity() {

    private lateinit var mazeView: MazeView
    private lateinit var txtTimer: TextView
    private lateinit var txtLevel: TextView

    private var timeLeft = 30
    private var level = 1

    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        mazeView = findViewById(R.id.mazeView)
        txtTimer = findViewById(R.id.txtTimer)
        txtLevel = findViewById(R.id.txtLevel)

        txtTimer.text = timeLeft.toString()
        txtLevel.text = "Level: $level"

        setupControls()
        startTimer()
    }

    private fun startTimer() {
        timer?.cancel()

        timer = object : CountDownTimer(30000, 1000) {
            override fun onTick(ms: Long) {
                timeLeft--
                txtTimer.text = timeLeft.toString()
                if (timeLeft <= 0) {
                    Toast.makeText(this@GameActivity, "Time up!", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
            override fun onFinish() {}
        }
        timer!!.start()
    }

    private fun setupControls() {
        findViewById<Button>(R.id.btnUp).setOnClickListener {
            mazeView.move(0, -1)
            checkExit()
        }
        findViewById<Button>(R.id.btnDown).setOnClickListener {
            mazeView.move(0, 1)
            checkExit()
        }
        findViewById<Button>(R.id.btnLeft).setOnClickListener {
            mazeView.move(-1, 0)
            checkExit()
        }
        findViewById<Button>(R.id.btnRight).setOnClickListener {
            mazeView.move(1, 0)
            checkExit()
        }
    }

    private fun checkExit() {
        if (mazeView.reachedExit()) {
            level++
            txtLevel.text = "Level: $level"

            timeLeft = 30
            txtTimer.text = timeLeft.toString()

            mazeView.nextLevel()
            startTimer()

            Toast.makeText(this, "Level $level!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
