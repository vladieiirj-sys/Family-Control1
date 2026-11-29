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
    private val blue = Color.rgb(116, 164, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 24) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun makeText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(null, Typeface.BOLD)
    }

    private fun newPage(): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(28))
            setBackgroundColor(bg)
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
        }

        box.addView(makeText("$emoji   $title", 18f, white, true))
        box.addView(makeText(description, 13f, muted))

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, dp(7), 0, dp(7))
        layout.addView(box, params)
    }

    private fun showPage(title: String, description: String) {
        val layout = newPage()

        addText(layout, "FAMILY CONTROL", 13f, blue, true)
        addText(layout, title, 27f, white, true)
        addText(layout, description, 15f, muted)

        addCard(layout, "📋", "Статус модуля",
            "Начальная версия. Функции будут подключены поэтапно.") {}

        addCard(layout, "🏠", "На главную",
            "Вернуться в Command Center") {
            showHome()
        }

        setContentView(ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(layout)
        })
    }

    private fun showHome() {
        val layout = newPage()

        addText(layout, "🛡 FAMILY CONTROL", 26f, white, true)
        addText(layout, "COMMAND CENTER  •  VERSION 1.0",
            12f, blue, true)

        val welcome = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(18))
            background = rounded(Color.rgb(43, 58, 96), 25)
        }

        welcome.addView(
            makeText("Семейный командный центр", 21f, white, true)
        )
        welcome.addView(
            makeText("Единое управление безопасностью семьи",
                13f, muted)
        )

        val welcomeParams = LinearLayout.LayoutParams(-1, -2)
        welcomeParams.setMargins(0, dp(20), 0, dp(16))
        layout.addView(welcome, welcomeParams)

        addText(layout, "ОБЩИЙ СТАТУС", 13f, blue, true)

        addCard(layout, "📱", "Устройства семьи",
            "Управление Parent и Child устройствами") {
            showPage("Устройства семьи",
                "Подключение устройств появится после настройки Family Cloud.")
        }

        addCard(layout, "🤖", "Family AI Guardian",
            "Помощник и контроль выполнения правил") {
            showPage("Family AI Guardian",
                "Настройка полномочий и возможностей AI.")
        }

        addText(layout, "СИСТЕМА ЗАЩИТЫ", 13f, blue, true)

        addCard(layout, "🛡", "Family System Guard",
            "Защита настроек устройства") {
            showPage("Family System Guard",
                "Настройки защиты и обнаружение изменений.")
        }

        addCard(layout, "🔞", "Family Content Shield",
            "Фильтрация нежелательного содержимого") {
            showPage("Family Content Shield",
                "Настройка семейных фильтров.")
        }

        addCard(layout, "🔒", "Family App Lock",
            "Правила доступа к приложениям") {
            showPage("Family App Lock",
                "Настройка расписаний и ограничений.")
        }

        addCard(layout, "📍", "Family GeoSafe",
            "Геозоны и безопасность маршрутов") {
            showPage("Family GeoSafe",
                "Настройка геозон с необходимыми разрешениями.")
        }

        addCard(layout, "🆘", "Family SOS Center",
            "Экстренная помощь") {
            showPage("Family SOS Center",
                "Экстренные контакты и помощь.")
        }

        addText(layout, "МОНИТОРИНГ И УПРАВЛЕНИЕ",
            13f, blue, true)

        addCard(layout, "📊", "Family Activity Monitor",
            "Статистика активности устройств") {
            showPage("Family Activity Monitor",
                "История событий и статистика.")
        }

        addCard(layout, "🔔", "Family Notification Center",
            "Системные уведомления") {
            showPage("Family Notification Center",
                "Уведомления для родителя.")
        }

        addCard(layout, "📋", "Family Audit Center",
            "Журнал действий и решений AI") {
            showPage("Family Audit Center",
                "История действий системы.")
        }

        addCard(layout, "👕", "Family Dress Guard",
            "Правила одежды и добровольные видеоотчёты") {
            showPage("Family Dress Guard",
                "Настройка прозрачных проверок по правилам родителя.")
        }

        addText(layout, "FAMILY CONTROL 1.0",
            11f, muted)

        setContentView(ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(layout)
        })
    }
}
