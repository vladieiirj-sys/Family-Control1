
package com.familycontrol.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(12, 16, 32)
    private val card = Color.rgb(29, 37, 61)
    private val cardLight = Color.rgb(39, 51, 79)
    private val white = Color.WHITE
    private val muted = Color.rgb(166, 180, 207)
    private val blue = Color.rgb(105, 145, 255)
    private val purple = Color.rgb(170, 135, 255)
    private val green = Color.rgb(112, 220, 180)
    private val orange = Color.rgb(255, 190, 125)

    private var currentTab = "Контроль"
    private var currentFolder: String? = null
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout

    private data class Folder(
        val name: String,
        val icon: String,
        val color: Int,
        val modules: List<Pair<String, String>>
    )

    private val folders = listOf(
        Folder("Безопасность", "🛡", blue, listOf(
            "Family System Guard" to "🛡",
            "Family Content Shield" to "🔒",
            "Family Malware Shield" to "🦠",
            "Family App Scanner" to "🔍",
            "Family Anti-Scam" to "🚨",
            "Family Threat Intelligence" to "🧠",
            "Family Risk Detector" to "⚠",
            "Family Stranger Alert" to "👤",
            "Family Privacy Guard" to "🔐",
            "Family Identity Guard" to "🪪"
        )),
        Folder("Геолокация и SOS", "📍", green, listOf(
            "Family GeoSafe" to "📍",
            "Family SOS Center" to "🆘",
            "Family Safe Journey" to "🚗",
            "Family Anti-Theft" to "🔐",
            "Family Emergency Mode" to "🚨",
            "Family Device Recovery" to "📱"
        )),
        Folder("Устройство", "📱", purple, listOf(
            "Family App Lock" to "🔒",
            "Family Activity Monitor" to "📊",
            "Family Device Health" to "❤️",
            "Family Permission Center" to "🔑",
            "Family Remote Management" to "⚙",
            "Family Multi-Device" to "📱",
            "Family Backup & Recovery" to "💾",
            "Family Update Guard" to "🔄",
            "Family Tamper Detection" to "🚧",
            "Family Battery Guard" to "🔋",
            "Family Storage Guard" to "🗂"
        )),
        Folder("Интернет и общение", "🌐", Color.rgb(100, 210, 230), listOf(
            "Family Network Guard" to "🌐",
            "Family Firewall" to "🔥",
            "Family Download Guard" to "⬇",
            "Family Cyberbullying Shield" to "💬",
            "Family Digital Footprint" to "👣",
            "Family Connect" to "🔗",
            "Family Bluetooth Guard" to "ᛒ"
        )),
        Folder("Режимы и расписание", "📅", orange, listOf(
            "Family School Mode" to "🎓",
            "Family Sleep Guard" to "🌙",
            "Family Smart Rules" to "📋",
            "Family Calendar" to "📅",
            "Family Break Reminder" to "☕",
            "Family Routine" to "🔁",
            "Family Focus Guard" to "🎯",
            "Family Behavior Analytics" to "📈"
        )),
        Folder("Камера и датчики", "📷", purple, listOf(
            "Family Camera Guard" to "📷",
            "Family Sensor Guard" to "📡",
            "Family Dress Guard" to "👕"
        )),
        Folder("Family AI", "🧠", purple, listOf(
            "Family AI Guardian" to "🧠",
            "Family AI Coach" to "🎓",
            "Family AI Reports" to "📊",
            "Family AI Recommendations" to "💡",
            "Family AI Learning" to "📚",
            "Family AI Strictness" to "⚖",
            "Family AI Authority" to "🔑"
        ))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showMain()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun shape(color: Int, radius: Int = 20) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun text(
        value: String,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(null, Typeface.BOLD)
    }

    private fun page(): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(18))
            setBackgroundColor(bg)
        }

    private fun addLabel(
        parent: LinearLayout,
        value: String,
        size: Float = 15f,
        color: Int = white,
        bold: Boolean = false
    ) {
        val label = text(value, size, color, bold)
        label.setPadding(0, dp(5), 0, dp(5))
        parent.addView(label)
    }

    private fun addCard(
        parent: LinearLayout,
        title: String,
        subtitle: String,
        icon: String = "◇",
        action: () -> Unit
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = shape(card, 18)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        val iconView = text(icon, 25f, blue, true)
        iconView.gravity = Gravity.CENTER
        box.addView(iconView, LinearLayout.LayoutParams(dp(42), dp(42)))

        val labels = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        labels.addView(text(title, 15f, white, true))
        labels.addView(text(subtitle, 11f, muted))
        box.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        box.addView(text("›", 27f, muted))

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, dp(5), 0, dp(5))
        parent.addView(box, params)
    }

    private fun addTile(
        parent: LinearLayout,
        title: String,
        subtitle: String,
        icon: String,
        accent: Int,
        action: () -> Unit
    ) {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(7), dp(12), dp(7), dp(12))
            background = shape(card, 19)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        tile.addView(
            text(icon, 29f, accent, true).apply {
                gravity = Gravity.CENTER
            }
        )

        tile.addView(
            text(title, 13f, white, true).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(5), 0, dp(2))
            }
        )

        tile.addView(
            text(subtitle, 10f, muted).apply {
                gravity = Gravity.CENTER
            }
        )

        val params = LinearLayout.LayoutParams(0, dp(125), 1f)
        params.setMargins(dp(4), dp(4), dp(4), dp(4))
        parent.addView(tile, params)
    }

    private fun addGrid(
        parent: LinearLayout,
        items: List<Triple<String, String, () -> Unit>>,
        accent: Int = blue
    ) {
        var index = 0

        while (index < items.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            val first = items[index]
            addTile(
                row, first.first, "Открыть",
                first.second, accent, first.third
            )

            if (index + 1 < items.size) {
                val second = items[index + 1]
                addTile(
                    row, second.first, "Открыть",
                    second.second, accent, second.third
                )
            } else {
                row.addView(
                    LinearLayout(this),
                    LinearLayout.LayoutParams(0, dp(125), 1f)
                )
            }

            parent.addView(row)
            index += 2
        }
    }

    private fun showMain() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(7), dp(5), dp(7))
            background = shape(Color.rgb(22, 29, 49), 0)
        }

        val tabs = listOf(
            "◷" to "Экранное время",
            "🛡" to "Контроль",
            "⚙" to "Настройки"
        )

        tabs.forEach { tab ->
            val selected = currentTab == tab.second

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(5), dp(4), dp(5))
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    currentTab = tab.second
                    currentFolder = null
                    renderTab()
                    updateNavigation(nav)
                }
            }

            item.addView(
                text(
                    tab.first,
                    19f,
                    if (selected) blue else muted,
                    selected
                ).apply { gravity = Gravity.CENTER }
            )

            item.addView(
                text(
                    tab.second,
                    10f,
                    if (selected) blue else muted,
                    selected
                ).apply { gravity = Gravity.CENTER }
            )

            nav.addView(
                item,
                LinearLayout.LayoutParams(0, -2, 1f)
            )
        }

        root.addView(nav)
        setContentView(root)
        renderTab()
    }

    private fun updateNavigation(nav: LinearLayout) {
        nav.removeAllViews()

        val tabs = listOf(
            "◷" to "Экранное время",
            "🛡" to "Контроль",
            "⚙" to "Настройки"
        )

        tabs.forEach { tab ->
            val selected = currentTab == tab.second

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(5), dp(4), dp(5))
                isClickable = true
                setOnClickListener {
                    currentTab = tab.second
                    currentFolder = null
                    renderTab()
                    updateNavigation(nav)
                }
            }

            item.addView(
                text(
                    tab.first, 19f,
                    if (selected) blue else muted
                ).apply { gravity = Gravity.CENTER }
            )

            item.addView(
                text(
                    tab.second, 10f,
                    if (selected) blue else muted,
                    selected
                ).apply { gravity = Gravity.CENTER }
            )

            nav.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }
    }

    private fun renderTab() {
        content.removeAllViews()

        when (currentTab) {
            "Контроль" -> showControl()
            "Экранное время" -> showScreenTime()
            "Настройки" -> showSettings()
        }
    }

    private fun showControl() {
        addLabel(content, "FAMILY CONTROL", 12f, blue, true)
        addLabel(content, "Контроль", 29f, white, true)
        addLabel(
            content,
            "Защита, безопасность и управление устройствами",
            13f, muted
        )

        if (currentFolder == null) {
            showFolders()
        } else {
            showFolder(currentFolder!!)
        }
    }

    private fun showFolders() {
        addCard(
            content,
            "Центр защиты",
            "Общий статус системы",
            "🛡"
        ) {
            showModule("Центр защиты")
        }

        addLabel(content, "ИНСТРУМЕНТЫ КОНТРОЛЯ", 13f, blue, true)

        val items = folders.map { folder ->
            Triple(folder.name, folder.icon, {
                currentFolder = folder.name
                renderTab()
            })
        }

        addGrid(content, items, purple)
    }

    private fun showFolder(name: String) {
        val folder = folders.firstOrNull { it.name == name } ?: return

        addCard(
            content,
            "← Назад к папкам",
            "Вернуться к разделу «Контроль»",
            "↩"
        ) {
            currentFolder = null
            renderTab()
        }

        addLabel(content, folder.name, 25f, white, true)
        addLabel(
            content,
            "${folder.modules.size} инструментов",
            13f, muted
        )

        val moduleTiles = folder.modules.map { module ->
            Triple(module.first, module.second, {
                showModule(module.first)
            })
        }

        addGrid(content, moduleTiles, folder.color)
    }

    private fun showModule(name: String) {
        content.removeAllViews()

        addLabel(content, "FAMILY CONTROL", 12f, blue, true)
        addCard(
            content,
            "← Назад",
            "Вернуться к предыдущему экрану",
            "↩"
        ) {
            renderTab()
        }

        addLabel(content, name, 25f, white, true)
        addLabel(content, "Настройки модуля", 15f, muted)

        addCard(
            content,
            "Статус функции",
            "Интерфейс подготовлен. Реальная работа зависит от разрешений Android и подключения сервиса.",
            "●"
        ) {}

        addCard(
            content,
            "Права и разрешения",
            "Настройки доступа будут подключены отдельно.",
            "🔑"
        ) {}

        addCard(
            content,
            "Журнал событий",
            "Здесь будут отображаться действия модуля.",
            "📋"
        ) {}
    }

    private fun showScreenTime() {
        addLabel(content, "FAMILY CONTROL", 12f, blue, true)
        addLabel(content, "Экранное время", 27f, white, true)
        addLabel(
            content,
            "Настройки времени использования устройства",
            13f, muted
        )

        addCard(
            content,
            "Дневной лимит",
            "Родитель самостоятельно задаёт допустимое время",
            "⏱"
        ) {
            showModule("Дневной лимит")
        }

        addCard(
            content,
            "Перерывы",
            "Напоминания об отдыхе",
            "☕"
        ) {
            showModule("Перерывы")
        }

        addCard(
            content,
            "Расписание",
            "Правила по дням недели",
            "📅"
        ) {
            showModule("Расписание")
        }

        addCard(
            content,
            "Режимы контроля",
            "Мягкий • Стандартный • Строгий • Максимальный • Пользовательский",
            "🛡"
        ) {
            showModule("Режимы контроля")
        }

        addCard(
            content,
            "Наказания и последствия",
            "Настраиваемые родителем ограничения",
            "⚖"
        ) {
            showModule("Наказания и последствия")
        }

        addCard(
            content,
            "Статистика",
            "Отчёты об использовании устройства",
            "📊"
        ) {
            showModule("Статистика")
        }
    }

    private fun showSettings() {
        addLabel(content, "FAMILY CONTROL", 12f, blue, true)
        addLabel(content, "Настройки", 27f, white, true)

        val groups = listOf(
            "Родительский аккаунт" to "👤",
            "Семья и участники" to "👨‍👩‍👧",
            "Устройства" to "📱",
            "Безопасность" to "🔐",
            "Полномочия Family AI" to "🧠",
            "Родительские разрешения" to "🔑",
            "Уведомления" to "🔔",
            "Семейная инфраструктура" to "☁",
            "Приложение и данные" to "⚙",
            "О приложении" to "ℹ"
        )

        groups.forEach { item ->
            addCard(
                content,
                item.first,
                "Открыть раздел настроек",
                item.second
            ) {
                showSettingsGroup(item.first)
            }
        }
    }

    private fun showSettingsGroup(name: String) {
        content.removeAllViews()

        addCard(
            content,
            "← Назад",
            "Вернуться к настройкам",
            "↩"
        ) {
            showSettings()
        }

        addLabel(content, name, 25f, white, true)

        val subItems = when (name) {
            "Семейная инфраструктура" -> listOf(
                "Family Cloud",
                "Family ID",
                "Family Connection Manager"
            )

            "Приложение и данные" -> listOf(
                "Внешний вид",
                "Язык",
                "Данные и конфиденциальность",
                "Подписка"
            )

            "Безопасность" -> listOf(
                "PIN-код",
                "Биометрия",
                "Двухфакторная защита"
            )

            "Полномочия Family AI" -> listOf(
                "Разрешённые действия",
                "Запрещённые действия",
                "Автономные полномочия",
                "Журнал решений AI"
            )

            else -> listOf(
                "Основные параметры",
                "Управление доступом",
                "Дополнительные настройки"
            )
        }

        subItems.forEach { item ->
            addCard(content, item, "Открыть настройки", "⚙") {
                showModule(item)
            }
        }
    }
}
