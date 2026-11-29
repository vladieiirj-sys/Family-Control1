package com.familycontrol.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
            setBackgroundColor(Color.rgb(13, 17, 35))
        }

        val title = TextView(this).apply {
            text = "FAMILY CONTROL"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "SMART FAMILY PROTECTION"
            textSize = 13f
            setTextColor(Color.rgb(120, 140, 255))
            gravity = Gravity.CENTER
        }

        layout.addView(title)
        layout.addView(subtitle)

        addButton(layout, "👨 Родительский режим")
        addButton(layout, "👦 Детский режим")
        addButton(layout, "🛡 Уровни контроля")
        addButton(layout, "🤖 Family AI")
        addButton(layout, "📊 Family Monitor")

        setContentView(layout)
    }

    private fun addButton(layout: LinearLayout, text: String) {
        val button = Button(this).apply {
            this.text = text
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(65, 75, 170))
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            65
        )

        params.setMargins(0, 14, 0, 0)
        layout.addView(button, params)
    }
}
