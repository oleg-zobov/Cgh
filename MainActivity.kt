package com.cc4lstyle.launcher

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView
import android.widget.Toast
import android.provider.MediaStore

class MainActivity : Activity() {
    private val bg = Color.rgb(7, 12, 25)
    private val panel = Color.rgb(17, 27, 49)
    private val cyan = Color.rgb(30, 213, 244)
    private val white = Color.rgb(239, 246, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(bg)
            setPadding(22, 18, 22, 18)
        }

        val rail = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(12, 22, 42))
            setPadding(10, 12, 10, 12)
        }
        listOf("⌂" to "Домой", "♫" to "Музыка", "ᛒ" to "Bluetooth", "▣" to "Приложения", "⚙" to "Настройки").forEach {
            val b = Button(this).apply {
                text = it.first
                textSize = 25f
                setTextColor(cyan)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener {
                    when (it.second) {
                        "Музыка" -> launch(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC))
                        "Bluetooth" -> openBluetoothSettings()
                        "Приложения" -> launch(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER))
                        "Настройки" -> launch(Intent(android.provider.Settings.ACTION_SETTINGS))
                    }
                }
            }
            rail.addView(b, LinearLayout.LayoutParams(72, 76))
        }
        root.addView(rail)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 8, 8, 8)
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val clock = TextClock(this).apply {
            format12Hour = "HH:mm"
            format24Hour = "HH:mm"
            textSize = 54f
            setTextColor(white)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        }
        top.addView(clock, LinearLayout.LayoutParams(0, 100, 1f))
        val date = TextClock(this).apply {
            format12Hour = "EEE, d MMMM"
            format24Hour = "EEE, d MMMM"
            textSize = 18f
            setTextColor(cyan)
        }
        top.addView(date)
        content.addView(top)

        val cards = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        cards.addView(card("МУЗЫКА", "Открыть музыкальный плеер", "♫", 1f) {
            launch(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC))
        })
        cards.addView(card("КАМЕРА", "Открыть приложение камеры", "▣", 1f) {
            openCameraApp()
        })
        cards.addView(card("BLUETOOTH", "Устройства и подключение", "ᛒ", 1f) {
            openBluetoothSettings()
        })
        content.addView(cards, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        bottom.addView(actionButton("РАДИО") {
            Toast.makeText(this, "Радио: назначим штатное приложение после проверки его имени пакета", Toast.LENGTH_LONG).show()
        }, LinearLayout.LayoutParams(0, 76, 1f))
        bottom.addView(actionButton("НАВИГАЦИЯ") {
            val map = packageManager.getLaunchIntentForPackage("com.google.android.apps.maps")
            if (map != null) launch(map) else launch(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("geo:0,0?q=")))
        }, LinearLayout.LayoutParams(0, 76, 1f))
        bottom.addView(actionButton("ВСЕ ПРИЛОЖЕНИЯ") {
            launch(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER))
        }, LinearLayout.LayoutParams(0, 76, 1f))
        content.addView(bottom)
        root.addView(content, LinearLayout.LayoutParams(0, -1, 1f))
        setContentView(root)
    }

    private fun card(title: String, subtitle: String, glyph: String, weight: Float, click: () -> Unit): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(panel)
            setPadding(18, 20, 18, 20)
            setOnClickListener { click() }
        }
        val icon = TextView(this).apply {
            text = glyph
            textSize = 42f
            setTextColor(cyan)
            gravity = Gravity.CENTER
        }
        val heading = TextView(this).apply {
            text = title
            textSize = 17f
            setTextColor(white)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val desc = TextView(this).apply {
            text = subtitle
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        box.addView(icon)
        box.addView(heading)
        box.addView(desc)
        return box.apply {
            val lp = LinearLayout.LayoutParams(0, -1, weight)
            lp.setMargins(10, 10, 10, 10)
            layoutParams = lp
        }
    }

    private fun actionButton(label: String, click: () -> Unit) = Button(this).apply {
        text = label
        textSize = 13f
        setTextColor(white)
        setBackgroundColor(Color.rgb(25, 55, 88))
        setOnClickListener { click() }
    }

    private fun openBluetoothSettings() {
        // Открываем системные настройки Bluetooth: подключение и выбор устройств
        // выполняются штатной системой Android/прошивкой TEYES.
        launch(Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    private fun openCameraApp() {
        // Пробуем открыть приложение камеры, установленное производителем.
        // На разных версиях прошивки TEYES пакет камеры может отличаться.
        val candidates = listOf(
            Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
            Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.APP_CAMERA"),
            Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        )
        for (intent in candidates) {
            if (intent.resolveActivity(packageManager) != null) {
                launch(intent)
                return
            }
        }
        Toast.makeText(this, "Приложение камеры не найдено. Штатная камера заднего вида должна запускаться самой магнитолой при включении задней передачи.", Toast.LENGTH_LONG).show()
    }

    private fun launch(intent: Intent) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Не удалось открыть приложение. Нужно назначить штатный пакет.", Toast.LENGTH_SHORT).show()
        }
    }
}
