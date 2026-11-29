package com.familycontrol.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val bg = Color.rgb(13, 19, 38)
    private val card = Color.rgb(30, 42, 69)
    private val white = Color.WHITE
    private val muted = Color.rgb(175, 190, 218)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 24): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun makeText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun newPage(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(28))
            setBackgroundColor(bg)
        }
    }

    private fun addText(
        layout: LinearLayout,
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) {
        val view = makeText(value, size, color, bold)
        view.setPadding(0, dp(7), 0, dp(7))
        layout.addView(view)
    }

    private fun addCard(
        layout: LinearLayout,
        emoji: String,
        title: String,
        description: String,
        action: () -> Unit
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(19), dp(15), dp(19), dp(15))
            background = rounded(card, 23)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
            elevation = dp(3).toFloat()
        }

        val heading = makeText("$emoji   $title", 18f, white, true)
        val sub = makeText(description, 13f, muted)

        box.addView(heading)
        box.addView(sub)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, dp(7), 0, dp(7))
        layout.addView(box, params)
    }

    private fun showPage(title: String, description: String) {
        val layout = newPage()

        addText(layout, "FAMILY CONTROL", 13f,
            Color.rgb(116, 164, 255), true)

        addText(layout, title, 27f, white, true)
        addText(layout, description, 15f, muted)

        addCard(layout, "📋", "Обзор", "Раздел открыт", {}) 

        addCard(layout, "🏠", "На главную",
            "Вернуться к главному экрану") {
            showHome()
        }

        addText(layout,
            "Это начальный интерфейс раздела. Его функции будем добавлять постепенно.",
            13f, muted)

        setContentView(layout)
    }

    private fun showHome() {
        val layout = newPage()

        addText(layout, "🛡 FAMILY CONTROL", 27f, white, true)
        addText(layout, "SMART FAMILY PROTECTION",
            12f, Color.rgb(120, 157, 255), true)

        val welcome = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(18))
            background = rounded(
                Color.rgb(43, 58, 96), 25
            )
        }

        welcome.addView(
            makeText("Добро пожаловать!", 22f, white, true)
        )
        welcome.addView(
            makeText("Управление семейной безопасностью",
                13f, muted)
        )

        val welcomeParams = LinearLayout.LayoutParams(
            -1, -2
        )
        welcomeParams.setMargins(0, dp(22), 0, dp(15))
        layout.addView(welcome, welcomeParams)

        addCard(layout, "👨", "Родительский режим",
            "Управление настройками и правилами") {
            showPage("Родительский режим",
                "Панель управления родителем")
        }

        addCard(layout, "👦", "Детский режим",
            "Детский профиль и доступные функции") {
            showPage("Детский режим",
                "Интерфейс детского профиля")
        }

        addCard(layout, "🛡", "Уровни контроля",
            "Профили и ограничения") {
            showPage("Уровни контроля",
                "Настройка семейных профилей")
        }

        addCard(layout, "🤖", "Family AI",
            "Интеллектуальный помощник") {
            showPage("Family AI",
                "Демонстрационный экран помощника")
        }

        addCard(layout, "📊", "Family Monitor",
            "Мониторинг и отчёты") {
            showPage("Family Monitor",
                "Экран статистики и мониторинга")
        }

        addText(layout, "FAMILY CONTROL 1.0",
            11f, muted)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(layout)
        }

        setContentView(scroll)
    }
}
