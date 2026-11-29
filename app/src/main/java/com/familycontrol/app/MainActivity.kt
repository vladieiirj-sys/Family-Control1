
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
    private val white = Color.WHITE
    private val muted = Color.rgb(166, 180, 207)
    private val blue = Color.rgb(105, 145, 255)
    private val purple = Color.rgb(150, 112, 255)

    private var currentTab = "Контроль"
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout

    private val categories = listOf(
        "Защита устройства" to listOf(
            "Family System Guard", "Family App Scanner",
            "Family Anti-Theft", "Family Device Health",
            "Family Permission Center", "Family Privacy Guard",
            "Family Identity Guard", "Family Tamper Detection",
            "Family Update Guard", "Family Device Recovery",
            "Family Battery Guard", "Family Storage Guard",
            "Family Sensor Guard", "Family Bluetooth Guard",
            "Family Backup & Recovery"
        ),
        "Интернет и приложения" to listOf(
            "Family Content Shield", "Family App Lock",
            "Family Anti-Scam", "Family Network Guard",
            "Family Download Guard", "Family Firewall",
            "Family Malware Shield", "Family Digital Footprint",
            "Family Cyberbullying Shield", "Family Threat Intelligence"
        ),
        "Безопасность ребёнка" to listOf(
            "Family GeoSafe", "Family SOS Center",
            "Family Activity Monitor", "Family Risk Detector",
            "Family Stranger Alert", "Family Camera Guard",
            "Family Safe Journey", "Family Emergency Mode",
            "Family Dress Guard"
        ),
        "Режимы и правила" to listOf(
            "Family Sleep Guard", "Family School Mode",
            "Family Smart Rules", "Family Behavior Analytics",
            "Family Calendar", "Family Break Reminder",
            "Family Routine", "Family Focus Guard",
            "Family AI Strictness"
        ),
        "Family AI" to listOf(
            "Family AI Guardian", "Family AI Coach",
            "Family AI Reports", "Family AI Recommendations",
            "Family AI Learning", "Family AI Authority"
        ),
        "Семья и управление" to listOf(
            "Family Connect", "Family Multi-Device",
            "Family Remote Management", "Family Admin Center",
            "Family Sync Engine", "Family Notification Center",
            "Family Audit Center", "Family Command Center"
        ),
        "Семейная экономика" to listOf(
            "Family Coins", "Family Store", "Family Wallet",
            "Family Rewards", "Family Rewards Engine",
            "Family Purchase Approval", "Family Economy Control",
            "Family Auction", "Family Subscription Manager"
        ),
        "Дополнительные модули" to listOf(
            "Family Connect", "Family Threat Intelligence",
            "Family Permission Center"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showMain()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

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
        val t = text(value, size, color, bold)
        t.setPadding(0, dp(5), 0, dp(5))
        parent.addView(t)
    }

    private fun addCard(
        parent: LinearLayout,
        title: String,
        subtitle: String,
        action: () -> Unit
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(15), dp(14), dp(15), dp(14))
            background = shape(card)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        box.addView(text(title, 16f, white, true))
        box.addView(text(subtitle, 12f, muted))

        val params = LinearLayout.LayoutParams(
            -1, -2
        )
        params.setMargins(0, dp(5), 0, dp(5))
        parent.addView(box, params)
    }

    private fun addTile(
        parent: LinearLayout,
        title: String,
        subtitle: String,
        action: () -> Unit
    ) {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(10), dp(8), dp(10))
            background = shape(card, 18)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        tile.addView(
            text("◇", 27f, purple, true).apply {
                gravity = Gravity.CENTER
            }
        )
        tile.addView(
            text(title, 13f, white, true).apply {
                gravity = Gravity.CENTER
            }
        )
        tile.addView(
            text(subtitle, 10f, muted).apply {
                gravity = Gravity.CENTER
            }
        )

        val params = LinearLayout.LayoutParams(
            0, dp(132), 1f
        )
        params.setMargins(dp(4), dp(4), dp(4), dp(4))
        parent.addView(tile, params)
    }

    private fun addGrid(
        parent: LinearLayout,
        items: List<Pair<String, () -> Unit>>
    ) {
        var index = 0
        while (index < items.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            val first = items[index]
            addTile(row, first.first, "Открыть", first.second)

            if (index + 1 < items.size) {
                val second = items[index + 1]
                addTile(row, second.first, "Открыть", second.second)
            } else {
                val empty = LinearLayout(this)
                row.addView(
                    empty,
                    LinearLayout.LayoutParams(0, dp(132), 1f)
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
            setPadding(dp(5), dp(8), dp(5), dp(8))
            background = shape(Color.rgb(22, 29, 49), 0)
        }

        listOf("Экранное время", "Контроль", "Настройки").forEach { tab ->
            val item = text(
                tab,
                11f,
                if (currentTab == tab) blue else muted,
                currentTab == tab
            ).apply {
                gravity = Gravity.CENTER
                setPadding(dp(5), dp(12), dp(5), dp(12))
                setOnClickListener {
                    currentTab = tab
                    renderTab()
                }
            }

            nav.addView(
                item,
                LinearLayout.LayoutParams(0, -2, 1f)
            )
        }

        root.addView(nav)
        setContentView(root)
        renderTab()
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

        addCard(
            content,
            "🛡 Центр защиты",
            "Общий статус системы • демонстрационный экран"
        ) {
            showModule("Protection Center")
        }

        addCard(
            content,
            "Настройка модулей",
            "Открой категории и настрой отдельные функции"
        ) {
            showCategories()
        }

        addLabel(content, "БЫСТРЫЙ ДОСТУП", 13f, blue, true)

        addGrid(
            content,
            listOf(
                "GeoSafe" to { showModule("Family GeoSafe") },
                "SOS Center" to { showModule("Family SOS Center") },
                "Family AI" to { showModule("Family AI Guardian") },
                "Audit Center" to { showModule("Family Audit Center") }
            )
        )
    }

    private fun showCategories() {
        addLabel(content, "FAMILY CONTROL", 12f, blue, true)
        addLabel(content, "Настройка модулей", 26f, white, true)
        addLabel(
            content,
            "Выбери категорию. Внутри находятся отдельные модули.",
            13f, muted
        )

        addGrid(
            content,
            categories.map { category ->
                category.first to {
                    showCategory(category.first, category.second)
                }
            }
        )
    }

    private fun showCategory(
        name: String,
        modules: List<String>
    ) {
        addLabel(content, "КАТЕГОРИЯ", 12f, blue, true)
        addLabel(content, name, 25f, white, true)

        addGrid(
            content,
            modules.distinct().map { module ->
                module to { showModule(module) }
            }
        )

        addCard(content, "← Назад", "К категориям") {
            showCategories()
        }
    }

    private fun showModule(name: String) {
        addLabel(content, "FAMILY CONTROL", 12f, blue, true)
        addLabel(content, name, 25f, white, true)
        addLabel(
            content,
            "Настройки модуля",
            15f, muted
        )

        addCard(
            content,
            "Статус функции",
            "Интерфейс подготовлен. Реальная работа зависит от разрешений Android и подключения сервиса."
        ) {}

        addCard(
            content,
            "Права и разрешения",
            "Настройки доступа будут подключены отдельно."
        ) {}

        addCard(content, "← Назад", "Вернуться к категориям") {
            showCategories()
        }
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
            "Родитель самостоятельно задаёт допустимое время"
        ) {
            showModule("Дневной лимит")
        }

        addCard(
            content,
            "Расписание",
            "Правила по дням недели"
        ) {
            showModule("Расписание")
        }

        addCard(
            content,
            "Ночной режим",
            "Время отдыха и сна"
        ) {
            showModule("Ночной режим")
        }

        addCard(
            content,
            "Перерывы",
            "Напоминания об отдыхе"
        ) {
            showModule("Перерывы")
        }

        addCard(
            content,
            "Статистика",
            "Отчёты об использовании приложений"
        ) {
            showModule("Статистика")
        }

        addCard(
            content,
            "Режим управления",
            "Мягкий • Стандартный • Строгий • Свой"
        ) {
            showModule("Режим управления")
        }
    }

    private fun showSettings() {
        addLabel(content, "FAMILY CONTROL", 12f, blue, true)
        addLabel(content, "Настройки", 27f, white, true)

        val items = listOf(
            "Родительский аккаунт",
            "Семья и участники",
            "Устройства",
            "Family Cloud и Family ID",
            "Безопасность и PIN",
            "Биометрия и двухфакторная защита",
            "Роли и права родителей",
            "Разрешения Family AI",
            "Уведомления",
            "Подписка",
            "Внешний вид и язык",
            "Данные и конфиденциальность"
        )

        items.forEach { item ->
            addCard(content, item, "Открыть настройки") {
                showModule(item)
            }
        }
    }
}
