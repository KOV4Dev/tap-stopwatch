
package com.example.simplestopwatch

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var rootLayout: FrameLayout
    private lateinit var tvTime: TextView
    private lateinit var btnColorPicker: TextView

    // Zustände: 0 = Bereit/Tare, 1 = Läuft, 2 = Gestoppt
    private var state = 0
    private var startTime = 0L

    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            if (state == 1) {
                val elapsedMillis = SystemClock.elapsedRealtime() - startTime
                tvTime.text = formatTime(elapsedMillis)
                handler.postDelayed(this, 10) // alle 10 ms aktualisieren
            }
        }
    }

    // Einfache Farbpalette (Hex-Codes)
    private val colorPalette = listOf(
        "#000000", // Schwarz
        "#1E1E1E", // Dunkelgrau
        "#1B5E20", // Dunkelgrün
        "#0D47A1", // Dunkelblau
        "#B71C1C", // Dunkelrot
        "#4A148C", // Lila
        "#E65100", // Orange
        "#FFFFFF", // Weiß
        "#F5F5F5", // Hellgrau
        "#FFF9C4"  // Pastellgelb
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rootLayout = findViewById(R.id.rootLayout)
        tvTime = findViewById(R.id.tvTime)
        btnColorPicker = findViewById(R.id.btnColorPicker)

        // Gespeicherte Hintergrundfarbe laden
        val prefs = getSharedPreferences("StopwatchPrefs", Context.MODE_PRIVATE)
        val savedColor = prefs.getInt("bg_color", Color.BLACK)
        applyColor(savedColor)

        // 1. Tap -> Start, 2. Tap -> Stop, 3. Tap -> Tare (Reset)
        rootLayout.setOnClickListener {
            when (state) {
                0 -> {
                    startTime = SystemClock.elapsedRealtime()
                    state = 1
                    handler.post(updateRunnable)
                }
                1 -> {
                    state = 2
                    handler.removeCallbacks(updateRunnable)
                }
                2 -> {
                    state = 0
                    tvTime.text = "00:00.00"
                }
            }
        }

        // Farbpalette öffnen (löst den Stoppuhr-Tap nicht aus)
        btnColorPicker.setOnClickListener {
            showColorPickerDialog()
        }
    }

    private fun formatTime(millis: Long): String {
        val minutes = (millis / 60000)
        val seconds = (millis % 60000) / 1000
        val centiseconds = (millis % 1000) / 10
        return String.format("%02d:%02d.%02d", minutes, seconds, centiseconds)
    }

    private fun applyColor(color: Int) {
        rootLayout.setBackgroundColor(color)

        // Textfarbe automatisch an Helligkeit des Hintergrunds anpassen (Schwarz oder Weiß)
        val luminance = (0.299 * Color.red(color) +
                         0.587 * Color.green(color) +
                         0.114 * Color.blue(color)) / 255
        val textColor = if (luminance > 0.5) Color.BLACK else Color.WHITE
        tvTime.setTextColor(textColor)
    }

    private fun showColorPickerDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 32)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Farbe wählen")
            .setView(container)
            .create()

        for (hex in colorPalette) {
            val colorInt = Color.parseColor(hex)
            val colorSwatch = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    110
                ).apply {
                    setMargins(0, 10, 0, 10)
                }
                setBackgroundColor(colorInt)
                setOnClickListener {
                    applyColor(colorInt)
                    getSharedPreferences("StopwatchPrefs", Context.MODE_PRIVATE)
                        .edit()
                        .putInt("bg_color", colorInt)
                        .apply()
                    dialog.dismiss()
                }
            }
            container.addView(colorSwatch)
        }

        dialog.show()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateRunnable)
    }
}
