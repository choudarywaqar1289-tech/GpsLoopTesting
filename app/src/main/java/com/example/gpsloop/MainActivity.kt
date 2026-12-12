
package com.example.gpsloop

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private val names = listOf("Pakistan", "India", "Bahrain", "Saudi Arabia")
    private val coordinates = listOf(
        "31.5204, 74.3587",
        "28.6139, 77.2090",
        "26.2285, 50.5860",
        "24.7136, 46.6753"
    )

    private var index = 0
    private var running = false
    private var seconds = 0
    private val durations = mutableListOf(600, 120, 120, 120)

    private lateinit var locationText: TextView
    private lateinit var timerText: TextView

    private val ticker = object : Runnable {
        override fun run() {
            if (!running) return

            seconds--

            if (seconds <= 0) {
                index = (index + 1) % names.size
                seconds = durations[index]
                showLocation()
            }

            updateTimer()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 30, 24, 24)
        }

        val heading = TextView(this).apply {
            text = "GPS LOOP TESTER"
            textSize = 25f
            setTypeface(null, Typeface.BOLD)
        }

        locationText = TextView(this).apply {
            textSize = 21f
            gravity = Gravity.CENTER
            setPadding(0, 35, 0, 20)
        }

        timerText = TextView(this).apply {
            textSize = 19f
            gravity = Gravity.CENTER
        }

        val start = Button(this).apply {
            text = "START"
            setOnClickListener {
                if (!running) {
                    running = true
                    if (seconds <= 0) seconds = durations[index]
                    showLocation()
                    handler.post(ticker)
                }
            }
        }

        val pause = Button(this).apply {
            text = "PAUSE"
            setOnClickListener {
                running = false
                handler.removeCallbacks(ticker)
            }
        }

        val stop = Button(this).apply {
            text = "STOP"
            setOnClickListener {
                running = false
                handler.removeCallbacks(ticker)
                index = 0
                seconds = 0
                showLocation()
            }
        }

        layout.addView(heading)
        layout.addView(locationText)
        layout.addView(timerText)
        layout.addView(start)
        layout.addView(pause)
        layout.addView(stop)

        setContentView(layout)
        showLocation()
    }

    private fun showLocation() {
        locationText.text =
            names[index] + "\n" + coordinates[index]
        updateTimer()
    }

    private fun updateTimer() {
        val min = seconds / 60
        val sec = seconds % 60
        timerText.text = String.format(
            "Next jump: %02d:%02d", min, sec
        )
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }
}
