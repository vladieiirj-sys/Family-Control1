package com.familycontrol.app

import android.app.Activity
import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.content.Intent
import android.os.Process
import android.provider.Settings
import android.widget.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {

    private var bg = Color.rgb(15, 19, 24)
    private var card = Color.rgb(25, 32, 40)
    private var cardLight = Color.rgb(39, 49, 59)
    private var white = Color.WHITE
    private var muted = Color.rgb(166, 180, 207)
    private var blue = Color.rgb(131, 203, 255)
    private var purple = Color.rgb(170, 135, 255)
    private var green = Color.rgb(112, 220, 180)
    private var orange = Color.rgb(255, 190, 125)

    private var currentTab = "Главная"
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
        applyAppearance()
        if (savedInstanceState == null) showLaunchAnimation() else showMain()
    }

    private fun applyAppearance() {
        val mode=aiPrefs.getString("appearance","dark")
        val light=mode=="light"
        bg=if(light) Color.rgb(245,247,251) else if(mode=="amoled") Color.BLACK else Color.rgb(15,19,24)
        card=if(light) Color.WHITE else if(mode=="amoled") Color.rgb(12,12,12) else Color.rgb(25,32,40)
        cardLight=if(light) Color.rgb(222,235,250) else if(mode=="amoled") Color.rgb(25,25,25) else Color.rgb(39,49,59)
        white=if(light) Color.rgb(20,30,45) else Color.WHITE
        muted=if(light) Color.rgb(75,90,110) else Color.rgb(166,180,207)
        blue=if(light) Color.rgb(22,87,155) else Color.rgb(131,203,255)
        purple=if(light) Color.rgb(105,60,170) else Color.rgb(170,135,255)
        green=if(light) Color.rgb(0,115,75) else Color.rgb(112,220,180)
        orange=if(light) Color.rgb(150,75,0) else Color.rgb(255,190,125)
        window.statusBarColor=bg
        window.navigationBarColor=bg
        window.decorView.systemUiVisibility=(if(light) android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR else 0) or
            (if(light && android.os.Build.VERSION.SDK_INT>=26) android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0)
    }

    private fun showAppearance() {
        content.removeAllViews()
        addCard(content,"Назад","Настройки","‹") { showSettings() }
        addLabel(content,"Внешний вид",28f,white,true)
        for ((key,label) in listOf("light" to "Светлая","dark" to "Тёмная","amoled" to "AMOLED")) {
            addCard(content,label,if(aiPrefs.getString("appearance","dark")==key) "Выбрана" else "Применить","◇") {
                aiPrefs.edit().putString("appearance",key).apply()
                applyAppearance()
                showMain()
                showAppearance()
            }
        }
        val toggle=Switch(this).apply { text="Анимации переходов"; setTextColor(white); isChecked=aiPrefs.getBoolean("ui_animations",true) }
        content.addView(toggle)
        toggle.setOnCheckedChangeListener { _,checked -> aiPrefs.edit().putBoolean("ui_animations",checked).apply() }
    }

    private fun showLaunchAnimation() {
        val splash = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(bg)
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.family_logo)
            contentDescription = "Family Control"
            alpha = 0f
            scaleX = 0.78f
            scaleY = 0.78f
        }
        splash.addView(logo, LinearLayout.LayoutParams(dp(132), dp(132)))
        val brand = text("Family Control", 26f, white, true).apply { alpha = 0f; gravity = Gravity.CENTER }
        splash.addView(brand)
        setContentView(splash)
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(450).start()
        brand.animate().alpha(1f).setStartDelay(180).setDuration(350).start()
        splash.postDelayed({ if (!isFinishing && !isDestroyed) showMain() }, 950L)
    }

    override fun onResume() {
        super.onResume()
        reconcileManagedLimits()

        if (::content.isInitialized && currentTab == "Время" && !aiPrefs.getBoolean("child_mode",false)) {
            showScreenTime()
        }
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
        typeface = Typeface.create(if (bold) "sans-serif-medium" else "sans-serif", Typeface.NORMAL)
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

    private fun cleanIcon(icon: String): String = when (icon) {
        "🛡", "🔒", "🔐" -> "◇"
        "📍", "🆘", "🚨" -> "⊙"
        "📱", "📷" -> "▯"
        "🌐" -> "◎"
        "📅", "📋" -> "▤"
        "🧠", "💡" -> "✦"
        "📊", "📈" -> "▥"
        "⏱", "☕", "🌙" -> "◷"
        "🔑" -> "⚿"
        "💬" -> "□"
        "🔄", "🔁" -> "↻"
        else -> if (icon.any { Character.isSurrogate(it) } || icon.contains('\uFE0F')) "◇" else icon
    }

    private fun vectorIcon(symbol: String, tint: Int): ImageView = ImageView(this).apply {
        val res = when(cleanIcon(symbol)) {
            "⌂" -> R.drawable.fc_home
            "◷" -> R.drawable.fc_clock
            "✦" -> R.drawable.fc_spark
            "⚙" -> R.drawable.fc_settings
            "▯" -> R.drawable.fc_phone
            "▤" -> R.drawable.fc_calendar
            "◎" -> R.drawable.fc_globe
            "⊙" -> R.drawable.fc_pin
            else -> R.drawable.fc_shield
        }
        setImageResource(res)
        setColorFilter(tint)
        scaleType = ImageView.ScaleType.CENTER_INSIDE
        setPadding(dp(7),dp(7),dp(7),dp(7))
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

        val iconView = vectorIcon(icon, blue)
        iconView.background = shape(cardLight, 14)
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
            vectorIcon(icon, accent), LinearLayout.LayoutParams(dp(42),dp(42))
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
            addTile(row, first.first, "Открыть", first.second, accent, first.third)

            if (index + 1 < items.size) {
                val second = items[index + 1]
                addTile(row, second.first, "Открыть", second.second, accent, second.third)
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
            setPadding(dp(20), dp(16), dp(20), dp(20))
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }

        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(7), dp(5), dp(7))
            background = shape(card, 0)
        }

        updateNavigation(nav)

        root.addView(nav, LinearLayout.LayoutParams(-1,-2))
        // Recalculate on every window resize, including Samsung DeX and split screen.
        root.addOnLayoutChangeListener { view, left, _, right, _, _, _, _, _ ->
            val available = (right-left-view.paddingLeft-view.paddingRight).coerceAtLeast(0)
            val side = ((available-dp(840))/2).coerceAtLeast(0)
            val horizontal = dp(20)+side
            if (content.paddingLeft != horizontal || content.paddingRight != horizontal) {
                content.setPadding(horizontal,dp(16),horizontal,dp(20))
            }
            val navSide = dp(5)+((available-dp(640))/2).coerceAtLeast(0)
            if (nav.paddingLeft != navSide || nav.paddingRight != navSide) {
                nav.setPadding(navSide,dp(7),navSide,dp(7))
            }
        }
        root.setOnApplyWindowInsetsListener { view, insets ->
            val bars = if (android.os.Build.VERSION.SDK_INT >= 30) insets.getInsets(android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout()) else null
            view.setPadding(bars?.left ?: insets.systemWindowInsetLeft, bars?.top ?: insets.systemWindowInsetTop, bars?.right ?: insets.systemWindowInsetRight, bars?.bottom ?: insets.systemWindowInsetBottom)
            insets
        }
        setContentView(root)
        root.requestApplyInsets()
        renderTab()
    }

    private fun updateNavigation(nav: LinearLayout) {
        nav.removeAllViews()

        val tabs = listOf(
            "⌂" to "Главная",
            "◷" to "Время",
            "◇" to "Контроль",
            "✦" to "Family AI",
            "⚙" to "Настройки"
        )

        tabs.forEach { tab ->
            val selected = currentTab == tab.second

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(10), dp(4), dp(10))
                if (selected) background = shape(cardLight, 18)
                isClickable = true
                setOnClickListener {
                    currentTab = tab.second
                    currentFolder = null
                    content.animate().cancel()
                    renderTab()
                    updateNavigation(nav)
                    (content.parent as? ScrollView)?.scrollTo(0, 0)
                    if (aiPrefs.getBoolean("ui_animations", true)) {
                        content.alpha = 0f
                        content.translationY = dp(16).toFloat()
                        content.animate().alpha(1f).translationY(0f)
                            .setDuration(320L)
                            .setInterpolator(android.view.animation.DecelerateInterpolator())
                            .start()
                    } else {
                        content.alpha = 1f
                        content.translationY = 0f
                    }
                }
            }

            item.addView(
                vectorIcon(tab.first, if (selected) blue else muted).apply {
                    setPadding(0, 0, 0, 0)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                },
                LinearLayout.LayoutParams(dp(28), dp(28))
            )

            item.addView(
                text(tab.second, 12f, if (selected) blue else muted, selected)
                    .apply { gravity = Gravity.CENTER; maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END }
            )

            nav.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }
    }

    private fun renderTab() {
        if (aiPrefs.getBoolean("child_mode", false)) { showChildMode(); return }
        content.removeAllViews()

        when (currentTab) {
            "Главная" -> showDashboard()
            "Family AI" -> showAiChat()
            "Контроль" -> showControl()
            "Время" -> showScreenTime()
            "Настройки" -> showSettings()
        }
    }

    private fun showDashboard() {
        addLabel(content, "FAMILY / CONTROL", 12f, blue, true)
        addLabel(content, "Моя семья", 32f, white, true)
        addLabel(content, "Обзор текущего устройства", 14f, muted)
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(cardLight, card))
                .apply { cornerRadius = dp(26).toFloat() }
            setPadding(dp(22), dp(20), dp(22), dp(20))
        }
        val usage = if (hasUsageAccess()) try { getTodayUsage() } catch (e: Exception) { null } else null
        addLabel(hero, "СЕГОДНЯ · ЭКРАННОЕ ВРЕМЯ", 12f, blue, true)
        addLabel(hero, ManagedLimitRunner.elapsedToday(this)?.let { formatUsage(it) } ?: "—", 38f, white, true)
        val limit = LimitRules.dailyMinutes(aiPrefs)
        addLabel(hero, if (limit > 0) "Дневной лимит: $limit мин · без блокировки" else "Дневной лимит не задан", 13f, muted)
        content.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16); bottomMargin = dp(16) })
        addLabel(content, "Быстрые действия", 20f, white, true)
        addCard(content, "Family AI", "Локальный помощник", "✦") { showAiChat() }
        addCard(content, "Дневной лимит", "Настроить время использования", "◷") { showLimitEditor() }
        addCard(content, "Статистика", "Данные Android", "▥") { showScreenTime() }
        addLabel(content, "Устройства", 20f, white, true)
        addLabel(content, "Этот телефон · удалённые устройства пока не подключены", 14f, muted)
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
        addCard(content, "Центр защиты", "Общий статус системы", "🛡") {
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

        addCard(content, "← Назад к папкам", "Вернуться к разделу «Контроль»", "↩") {
            currentFolder = null
            renderTab()
        }

        addLabel(content, folder.name, 25f, white, true)
        addLabel(content, "${folder.modules.size} инструментов", 13f, muted)

        val moduleTiles = folder.modules.map { module ->
            Triple(module.first, module.second, {
                showModule(module.first)
            })
        }

        addGrid(content, moduleTiles, folder.color)
    }

    private fun showFamilyInfrastructure(name: String) {
        if(aiPrefs.getBoolean("child_mode",false)) { showChildMode(); return }
        content.removeAllViews()
        addCard(content,"Назад","Семейная инфраструктура","‹") { showSettingsGroup("Семейная инфраструктура") }
        addLabel(content,name,28f,white,true)
        val id=aiPrefs.getString("local_family_id",null)
        when(name) {
            "Family ID" -> {
                addLabel(content,"Локальный профиль семьи. Не является облачным аккаунтом.",14f,muted)
                addLabel(content,aiPrefs.getString("family_name","Моя семья").orEmpty(),22f,white,true)
                addLabel(content,id ?: "Профиль ещё не создан",14f,muted)
                addCard(content,if(id==null) "Создать профиль" else "Изменить название","Хранится на этом устройстве","◇") {
                    val field=EditText(this).apply { setSingleLine(true); setText(aiPrefs.getString("family_name","Моя семья")) }
                    android.app.AlertDialog.Builder(this).setTitle("Название семьи").setView(field)
                        .setNegativeButton("Отмена",null).setPositiveButton("Сохранить") { _,_ ->
                            val value=field.text.toString().trim().take(80)
                            if(value.isNotEmpty()) {
                                aiPrefs.edit().putString("family_name",value).putString("local_family_id",id ?: java.util.UUID.randomUUID().toString()).apply()
                                showFamilyInfrastructure(name)
                            }
                        }.show()
                }
            }
            "Family Cloud" -> {
                addLabel(content,"Облако не подключено",20f,orange,true)
                addLabel(content,"Семейные правила хранятся локально. Для синхронизации необходим сервер с аутентификацией и защищённым хранением.",14f,muted)
            }
            else -> {
                addLabel(content,"Текущее устройство",20f,white,true)
                addLabel(content,android.os.Build.MANUFACTURER+" "+android.os.Build.MODEL,16f,muted)
                addLabel(content,if(DevicePolicyBridge(this).ready()) "Управление Android доступно" else "Device Owner не настроен",14f,muted)
                addLabel(content,"Удалённые устройства не подключены. Без сервера безопасная привязка недоступна.",14f,muted)
            }
        }
    }

    private fun showModule(name: String) {
        if(name in listOf("Family ID","Family Cloud","Family Connection Manager","Family Remote Management","Family Multi-Device")) { showFamilyInfrastructure(name); return }
        if(name=="Family AI Memory") { showAiMemory(); return }
        if(name=="Биометрия") { showBiometricSettings(); return }
        if(name=="Внешний вид") { showAppearance(); return }
        if (name in listOf("Расписание", "Family Sleep Guard")) { showRestSchedule(); return }
        if (name in listOf("Лимиты приложений", "Family App Lock")) { showAppLimits(); return }
        if (name == "Дневной лимит") {
            showLimitEditor()
            return
        }
        if (name.startsWith("Family AI") || name in listOf("Разрешённые действия", "Запрещённые действия", "Автономные полномочия", "Журнал решений AI")) {
            showFamilyAi(name)
            return
        }
        content.removeAllViews()

        addLabel(content, "FAMILY CONTROL", 12f, blue, true)

        addCard(content, "← Назад", "Вернуться к предыдущему экрану", "↩") {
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

    private val aiPrefs by lazy { getSharedPreferences("family_rules", MODE_PRIVATE) }

    private val weekdays = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")

    private fun chooseDuration(initial: Int, save: (Int) -> Unit) {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        val hours = NumberPicker(this).apply { minValue = 0; maxValue = 24; value = initial.coerceIn(0,1440)/60 }
        val minutes = NumberPicker(this).apply { minValue = 0; maxValue = 59; value = initial.coerceIn(0,1440)%60 }
        row.addView(hours); row.addView(text("ч",16f)); row.addView(minutes); row.addView(text("мин",16f))
        android.app.AlertDialog.Builder(this).setTitle("Продолжительность").setView(row)
            .setNegativeButton("Отмена", null).setPositiveButton("Готово") { _, _ ->
                save((hours.value*60+minutes.value).coerceAtMost(1440))
            }.show()
    }

    private fun showAppLimits() {
        content.removeAllViews()
        addCard(content,"Назад","Экранное время","‹") { renderTab() }
        addLabel(content,"Лимиты приложений",28f,white,true)
        addLabel(content,"Настройки сохраняются локально. Фактическая блокировка пока не подключена.",14f,muted)
        val search = EditText(this).apply {
            hint = "Поиск приложений"
            setTextColor(white)
            setHintTextColor(muted)
            setSingleLine(true)
        }
        content.addView(search)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(list)
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(launcher,0)
            .distinctBy { it.activityInfo.packageName }
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(java.util.Locale.ROOT) }
        fun refresh(query: String) {
            list.removeAllViews()
            apps.filter { it.loadLabel(packageManager).toString().contains(query,true) }.forEach { app ->
                val pkg = app.activityInfo.packageName
                val name = app.loadLabel(packageManager).toString()
                val mode = aiPrefs.getString("app_mode_"+pkg,"unlimited")
                val minutes = aiPrefs.getInt("app_minutes_"+pkg,60)
                val status = when(mode) {
                    "limited" -> formatUsage(minutes*60000L)
                    "blocked" -> "Запланирована блокировка"
                    else -> "Без ограничений"
                }
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = shape(card,16)
                    setPadding(dp(14),dp(12),dp(14),dp(12))
                    isClickable = true
                    isFocusable = true
                }
                val image = ImageView(this).apply { setImageDrawable(app.loadIcon(packageManager)) }
                row.addView(image,LinearLayout.LayoutParams(dp(42),dp(42)))
                val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12),0,0,0) }
                addLabel(labels,name,15f,white,true)
                addLabel(labels,status,13f,muted)
                row.addView(labels,LinearLayout.LayoutParams(0,-2,1f))
                row.addView(text("›",24f,muted))
                row.setOnClickListener {
                    val options = arrayOf("Без ограничений","Установить лимит","Заблокировано (настройка)")
                    val selected = when(mode) { "limited" -> 1; "blocked" -> 2; else -> 0 }
                    android.app.AlertDialog.Builder(this).setTitle(name)
                        .setSingleChoiceItems(options,selected) { dialog, choice ->
                            dialog.dismiss()
                            if(choice==1) {
                                chooseDuration(minutes) { value ->
                                    aiPrefs.edit().putString("app_mode_"+pkg,"limited").putInt("app_minutes_"+pkg,value.coerceAtLeast(1)).apply()
                                    refresh(search.text.toString())
                                }
                            } else {
                                aiPrefs.edit().putString("app_mode_"+pkg,if(choice==2) "blocked" else "unlimited").apply()
                                refresh(search.text.toString())
                            }
                        }.setNegativeButton("Отмена",null).show()
                }
                list.addView(row,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = dp(8) })
            }
            if(list.childCount==0) addLabel(list,"Приложения не найдены",14f,muted)
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { refresh(s?.toString().orEmpty()) }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        refresh("")
    }

    private fun showLimitEditor() {
        content.removeAllViews()
        addCard(content, "Назад", "Экранное время", "‹") { renderTab() }
        addLabel(content, "Дневной лимит", 28f, white, true)
        addLabel(content, "Настройте доступное время на каждый день", 14f, muted)
        val enabled = Switch(this).apply {
            text = "Дневной лимит"
            setTextColor(white)
            isChecked = LimitRules.dailyEnabled(aiPrefs)
        }
        content.addView(enabled)
        enabled.setOnCheckedChangeListener { _, checked ->
            aiPrefs.edit().putBoolean("daily_enabled",checked).apply()
            reconcileManagedLimits()
            showLimitEditor()
        }
        if (!enabled.isChecked) return
        addCard(content, "Одинаково каждый день", "Установить общий лимит", "◷") {
            chooseDuration(LimitRules.baseDailyMinutes(aiPrefs, 0)) { value ->
                val edit = aiPrefs.edit()
                for (i in weekdays.indices) edit.putInt("day_"+i,value)
                edit.apply()
                reconcileManagedLimits()
                showLimitEditor()
            }
        }
        val notification = Switch(this).apply {
            text = "Уведомлять о достижении лимита"
            setTextColor(white)
            isChecked = LimitRules.dailyNotificationEnabled(aiPrefs)
        }
        content.addView(notification)
        notification.setOnCheckedChangeListener { _, checked ->
            aiPrefs.edit().putBoolean(LimitRules.DAILY_NOTIFICATION_KEY,checked).apply()
            reconcileManagedLimits()
        }
        addLabel(content,"Окончание дневного лимита сопровождается уведомлением. Автоматическая блокировка по общему лимиту пока не включена.",13f,muted)
        addLabel(content, "Расписание на неделю", 19f, white, true)
        weekdays.forEachIndexed { i, day ->
            val value = LimitRules.baseDailyMinutes(aiPrefs, i)
            addCard(content, day, if(value==0) "Без лимита" else formatUsage(value*60000L), "◷") {
                chooseDuration(value) { chosen ->
                    aiPrefs.edit().putInt("day_"+i,chosen).apply()
                    reconcileManagedLimits()
                    showLimitEditor()
                }
            }
        }
    }

    private fun showSchoolMode() {
        if (aiPrefs.getBoolean("child_mode",false)) { showChildMode(); return }
        content.removeAllViews()
        addCard(content,"Назад","Экранное время","‹") { renderTab() }
        addLabel(content,"Школьный режим",28f,white,true)
        addLabel(content,"Ограничиваются только приложения, поддерживаемые Android Device Policy. Системные приложения и звонки остаются доступны.",14f,muted)
        val enabled = Switch(this).apply { text="Школьное расписание"; setTextColor(white); isChecked=aiPrefs.getBoolean("school_enabled",false) }
        content.addView(enabled)
        enabled.setOnCheckedChangeListener { _, checked -> aiPrefs.edit().putBoolean("school_enabled",checked).apply(); reconcileManagedLimits() }
        val manual = Switch(this).apply { text="Включить вручную"; setTextColor(white); isChecked=aiPrefs.getBoolean("school_manual",false) }
        content.addView(manual)
        manual.setOnCheckedChangeListener { _,checked -> aiPrefs.edit().putBoolean("school_manual",checked).remove("school_pause_until").apply(); reconcileManagedLimits() }
        addCard(content,"Пауза школьного режима","На 30 минут","◷") {
            aiPrefs.edit().putLong("school_pause_until",System.currentTimeMillis()+1800000L).apply()
            reconcileManagedLimits()
            showSchoolMode()
        }
        addCard(content,"Школьная статистика","Оценка за сегодня по текущему расписанию","◷") {
            val result=if(hasUsageAccess()) runCatching { getTodayUsage(true) }.getOrNull() else null
            android.app.AlertDialog.Builder(this).setTitle("Школьная статистика")
                .setMessage(result?.let { rows -> "Всего: "+formatUsage(rows.sumOf { it.totalTimeInForeground })+"\n"+rows.take(10).joinToString("\n") { getAppLabel(it.packageName)+": "+formatUsage(it.totalTimeInForeground) } } ?: "Нет доступа к статистике")
                .setPositiveButton("Закрыть",null).show()
        }
        weekdays.forEachIndexed { i, day ->
            val toggle = Switch(this).apply { text=day; setTextColor(white); isChecked=aiPrefs.getBoolean("school_day_"+i,i<5) }
            content.addView(toggle)
            toggle.setOnCheckedChangeListener { _, checked -> aiPrefs.edit().putBoolean("school_day_"+i,checked).apply(); reconcileManagedLimits() }
            (listOf(Triple("school_start_"+i,"Начало",480),Triple("school_end_"+i,"Окончание",900)) +
                (0..2).flatMap { j -> listOf(Triple("school_break_start_"+i+"_"+j,"Перемена "+(j+1)+" — начало",0),Triple("school_break_end_"+i+"_"+j,"Перемена "+(j+1)+" — конец",0)) }).forEach { (key,label,default) ->
                val value=aiPrefs.getInt(key,default)
                addCard(content,label,String.format(java.util.Locale.ROOT,"%02d:%02d",value/60,value%60),"◷") {
                    android.app.TimePickerDialog(this,{ _,h,m -> aiPrefs.edit().putInt(key,h*60+m).apply(); reconcileManagedLimits(); showSchoolMode() },value/60,value%60,true).show()
                }
            }
        }
        addLabel(content,"Разрешённые приложения",20f,white,true)
        val policy=DevicePolicyBridge(this)
        packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)
            .distinctBy { it.activityInfo.packageName }.filter { policy.eligible(it.activityInfo.packageName) }
            .sortedBy { it.loadLabel(packageManager).toString() }.forEach { app ->
                val key="school_allow_"+app.activityInfo.packageName
                val toggle=Switch(this).apply { text=app.loadLabel(packageManager); setTextColor(white); isChecked=aiPrefs.getBoolean(key,false) }
                content.addView(toggle)
                toggle.setOnCheckedChangeListener { _,checked -> aiPrefs.edit().putBoolean(key,checked).apply(); reconcileManagedLimits() }
            }
    }

    private fun showRestSchedule() {

        content.removeAllViews()
        addCard(content,"Назад","Экранное время","‹") { renderTab() }
        addLabel(content,"Время отдыха",28f,white,true)
        addCard(content,"Школьный режим","Расписание и учебные приложения","▤") { showSchoolMode() }
        addLabel(content, "В детском режиме отображается статус времени отдыха.", 14f, muted)
        val enabled = Switch(this).apply {
            text = "Расписание отдыха"
            setTextColor(white)
            isChecked = aiPrefs.getBoolean("rest_enabled",false)
        }
        content.addView(enabled)
        enabled.setOnCheckedChangeListener { _, checked -> aiPrefs.edit().putBoolean("rest_enabled",checked).apply(); showRestSchedule() }
        if(!enabled.isChecked) return
        listOf(Triple("rest_start","Начало отдыха",21*60),Triple("rest_end","Окончание отдыха",7*60)).forEach { (key,label,default) ->
            val value = aiPrefs.getInt(key,default)
            addCard(content,label,String.format(java.util.Locale.ROOT,"%02d:%02d",value/60,value%60),"◷") {
                android.app.TimePickerDialog(this,{ _, h,m ->
                    aiPrefs.edit().putInt(key,h*60+m).apply(); showRestSchedule()
                },value/60,value%60,true).show()
            }
        }
        weekdays.forEachIndexed { i, day ->
            val toggle = Switch(this).apply { text = day; setTextColor(white); isChecked = aiPrefs.getBoolean("rest_day_"+i,true) }
            content.addView(toggle)
            toggle.setOnCheckedChangeListener { _, checked -> aiPrefs.edit().putBoolean("rest_day_"+i,checked).apply() }
        }
    }

    private fun showOnlineAiSettings() {
        if (aiPrefs.getBoolean("child_mode",false)) { showChildMode(); return }
        content.removeAllViews()
        addCard(content,"Назад","Family AI Chat","‹") { showAiChat() }
        addLabel(content,"Онлайн-ИИ",27f,white,true)
        addLabel(content,"Укажите HTTPS-адрес собственного AI-шлюза. Платный ключ OpenAI или другого провайдера хранится только на сервере, не в приложении.",14f,muted)
        val address = EditText(this).apply {
            hint="https://your-domain.example/api/chat"
            setSingleLine(true)
            setTextColor(white)
            setHintTextColor(muted)
            setText(aiPrefs.getString("ai_gateway_url","").orEmpty())
        }
        content.addView(address)
        val tokenField = EditText(this).apply {
            hint="Токен доступа к вашему серверу"
            setSingleLine(true)
            inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            setTextColor(white)
            setHintTextColor(muted)
            setText(aiPrefs.getString("ai_gateway_token","").orEmpty())
        }
        content.addView(tokenField)
        val toggle = Switch(this).apply {
            text="Использовать онлайн-ИИ"
            setTextColor(white)
            isChecked=aiPrefs.getBoolean("ai_online_enabled",false)
        }
        content.addView(toggle)
        addLabel(content,"При включении текст вопросов и часть истории отправляются на указанный сервер. Не отправляйте сюда пароли и конфиденциальные данные. Для семейного использования сервер должен проверять авторизацию, ограничивать запросы и соблюдать требования к детским данным.",13f,muted)
        addCard(content,"Сохранить настройки","Без хранения API-ключа на телефоне","✓") {
            val url=address.text.toString().trim()
            if(toggle.isChecked && (!url.startsWith("https://") || runCatching { java.net.URL(url).host.isNullOrBlank() }.getOrDefault(true) || tokenField.text.length < 24)) {
                Toast.makeText(this,"Нужны HTTPS-адрес и токен сервера (24+ символа)",Toast.LENGTH_LONG).show()
            } else {
                aiPrefs.edit().putString("ai_gateway_url",url)
                    .putString("ai_gateway_token",tokenField.text.toString())
                    .putBoolean("ai_online_enabled",toggle.isChecked).apply()
                showAiChat()
            }
        }
    }

    private fun showAiChat() {
        content.removeAllViews()
        addCard(content,"← Назад","Family AI","‹") { showFamilyAi("Family AI Guardian") }
        addLabel(content,"Family AI",29f,white,true)
        val endpoint = aiPrefs.getString("ai_gateway_url","").orEmpty().trim()
        val online = endpoint.isNotBlank() && aiPrefs.getBoolean("ai_online_enabled",false)
        addLabel(content,if(online) "● Онлайн • защищённое HTTPS-соединение" else "○ Локальный режим • без отправки данных",13f,if(online) green else muted)
        if (!aiPrefs.getBoolean("child_mode",false)) addCard(content,"Настройки AI","Онлайн-сервер и приватность","⚙") { showOnlineAiSettings() }
        if (!aiPrefs.getBoolean("child_mode", false)) {
            val pendingName = aiPrefs.getString("ai_unlock_request_name", "").orEmpty()
            addCard(content, "Запросы на разблокировку",
                if (pendingName.isNotBlank()) "Ожидает решения: $pendingName" else "Нет ожидающих запросов", "🔐") { reviewAiAppUnlock() }
            addCard(content, "Журнал Family AI", "История действий и отзыв временных разрешений", "◷") { showAiAudit() }
        }
        val history = aiPrefs.getString("chat_history","").orEmpty()
        if(history.isBlank()) {
            addLabel(content,"Привет! Спросите меня об экранном времени, расписании или семейных правилах.",16f,muted)
        } else {
            history.split("\n\n").filter { it.isNotBlank() }.takeLast(40).forEach { entry ->
                val yours = entry.startsWith("Вы: ")
                val label = text(if(yours) "ВЫ" else "FAMILY AI",11f,if(yours) blue else purple,true)
                val message = text(entry.removePrefix("Вы: ").removePrefix("Family AI: "),15f,white)
                val bubble = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(15),dp(11),dp(15),dp(11))
                    background = shape(if(yours) cardLight else card,18)
                    addView(label)
                    addView(message)
                }
                val row = LinearLayout(this).apply {
                    gravity = if(yours) Gravity.END else Gravity.START
                    addView(bubble,LinearLayout.LayoutParams(-2,-2).apply { width = (resources.displayMetrics.widthPixels*0.78f).toInt() })
                }
                content.addView(row,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(9) })
            }
        }
        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(6), dp(7), dp(6))
            background = shape(cardLight, 24)
        }
        val field = EditText(this).apply {
            hint = "Сообщение Family AI..."
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 16f
            minLines = 1
            maxLines = 4
            setSingleLine(false)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
            background = android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)
            filters = arrayOf(android.text.InputFilter.LengthFilter(500))
        }
        composer.addView(field, LinearLayout.LayoutParams(0, -2, 1f))
        val send = TextView(this).apply {
            text = "➤"
            textSize = 23f
            setTextColor(bg)
            gravity = Gravity.CENTER
            contentDescription = "Отправить сообщение"
            background = shape(blue, 22)
            isClickable = true
            isFocusable = true
        }
        composer.addView(send, LinearLayout.LayoutParams(dp(46), dp(46)))
        content.addView(composer, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(12)
            bottomMargin = dp(12)
        })
        if (!aiPrefs.getBoolean("child_mode", false)) {
            val contextToggle = Switch(this).apply {
                text = "Разрешить AI читать состояние приложения"
                textSize = 13f
                setTextColor(muted)
                isChecked = aiPrefs.getBoolean("ai_online_app_context", false)
                setOnCheckedChangeListener { _, checked ->
                    aiPrefs.edit().putBoolean("ai_online_app_context", checked).apply()
                }
            }
            content.addView(contextToggle)
        }
        if (!aiPrefs.getBoolean("child_mode", false)) {
            val controlSwitch = Switch(this).apply {
                text = "Разрешить AI безопасно ужесточать настройки"
                textSize = 13f
                setTextColor(muted)
                isChecked = aiPrefs.getBoolean("ai_autonomous_controls_enabled", false)
                setOnCheckedChangeListener { _, checked ->
                    aiPrefs.edit().putBoolean("ai_autonomous_controls_enabled", checked).apply()
                }
            }
            content.addView(controlSwitch)
            addLabel(content, "AI не увеличивает лимиты (0 мин), не снимает блокировки и не отключает защиту. Команды: «уменьши дневной лимит до 60 минут», «включи школьный режим».", 12f, muted)
            val lastChange = aiPrefs.getString("ai_control_last", "").orEmpty()
            if (lastChange.isNotBlank()) addLabel(content, "Последнее изменение AI: $lastChange", 12f, muted)
        }
        if (!aiPrefs.getBoolean("child_mode", false)) {
            addCard(content, "AI: включить школьное расписание",
                "Только при разрешённом автоуправлении", "◷") {
                val answer = FamilyAiPolicy.execute(aiPrefs, FamilyAiPolicy.Command.EnableSchoolSchedule)
                if (answer == "Школьное расписание включено.") {
                    appendAiAudit(answer)
                    reconcileManagedLimits()
                }
                android.app.AlertDialog.Builder(this).setTitle("Family AI")
                    .setMessage(answer).setPositiveButton("Понятно", null).show()
            }
            addCard(content, "AI: уменьшить дневной лимит",
                "Выбрать новое значение без увеличения", "◷") {
                val current = LimitRules.dailyMinutes(aiPrefs)
                val options = listOf(15, 30, 45, 60, 90, 120)
                    .filter { FamilyAiPolicy.mayTighten(current, it) }
                if (options.isEmpty()) {
                    Toast.makeText(this, "Нет доступных значений для уменьшения", Toast.LENGTH_LONG).show()
                } else {
                    android.app.AlertDialog.Builder(this).setTitle("Уменьшить дневной лимит")
                        .setItems(options.map { "$it минут" }.toTypedArray()) { _, index ->
                            val answer = FamilyAiPolicy.execute(aiPrefs,
                                FamilyAiPolicy.Command.TightenDailyLimit(options[index]))
                            if (answer.startsWith("Дневной лимит уменьшен")) {
                                appendAiAudit(answer)
                                reconcileManagedLimits()
                            }
                            android.app.AlertDialog.Builder(this).setTitle("Family AI")
                                .setMessage(answer).setPositiveButton("Понятно", null).show()
                        }.setNegativeButton("Отмена", null).show()
                }
            }
        }
        send.setOnClickListener {
            val question = field.text.toString().trim()
            val command = FamilyAiPolicy.parse(question)
            if (command != null) {
                val answer = FamilyAiPolicy.execute(aiPrefs, command)
                if (answer.startsWith("Дневной лимит уменьшен") || answer == "Школьное расписание включено.") {
                    appendAiAudit(answer)
                    reconcileManagedLimits()
                }
                val entry = "Вы: " + question.replace("\n", " ") + "\n\nFamily AI: " + answer
                val updated = (if (history.isBlank()) entry else history + "\n\n" + entry).takeLast(12000)
                aiPrefs.edit().putString("chat_history", updated).apply()
                showAiChat()
                return@setOnClickListener
            }
            if (question.isNotEmpty()) {
                if (online) {
                    val pairs = history.split("\n\n").filter { it.isNotBlank() }.takeLast(20)
                        .mapNotNull { item ->
                            when {
                                item.startsWith("Вы: ") -> "user" to item.removePrefix("Вы: ")
                                item.startsWith("Family AI: ") -> "assistant" to item.removePrefix("Family AI: ")
                                else -> null
                            }
                        } + listOfNotNull(
                            if (aiPrefs.getBoolean("ai_online_app_context", false) &&
                                !aiPrefs.getBoolean("child_mode", false)) {
                                val limit = LimitRules.dailyMinutes(aiPrefs)
                                val usage = if (aiPrefs.getBoolean("ai_allow_usage", true) && hasUsageAccess())
                                    runCatching { ManagedLimitRunner.elapsedToday(this) }.getOrNull()
                                else null
                                val appState = buildString {
                                    append("Контекст Family Control (только чтение; данные текущего устройства): ")
                                    append("Дневной лимит: ")
                                    append(if (limit > 0) limit.toString() + " минут" else "не задан")
                                    append("; школьное расписание: ")
                                    append(if (aiPrefs.getBoolean("school_enabled", false)) "включено" else "выключено")
                                    if (usage != null) {
                                        append("; экранное время сегодня: ")
                                        append(usage / 60000L)
                                        append(" минут")
                                    }
                                    append(". Изменения разрешены только локальным контроллером FamilyAiPolicy в родительском режиме при включённом разрешении. Самостоятельное увеличение лимита: 0 минут. Разблокировка приложений без одобрения родителя запрещена.")
                                }
                                "user" to appState
                            } else null
                        ) + ("user" to question)
                    val waiting = text("Family AI печатает…", 14f, muted)
                    content.addView(waiting)
                    send.isEnabled = false
                    send.alpha = 0.5f
                    Thread {
                        val response = runCatching { OnlineAiClient.ask(endpoint,aiPrefs.getString("ai_gateway_token","").orEmpty(),pairs) }
                        runOnUiThread {
                            if (!isFinishing && !isDestroyed) {
                                (waiting.parent as? android.view.ViewGroup)?.removeView(waiting)
                                send.isEnabled = true
                                send.alpha = 1f
                                response.onSuccess { answer ->
                                    val entry = "Вы: " + question.replace("\n"," ") + "\n\nFamily AI: " + answer
                                    val updated = ((if(history.isBlank()) "" else history+"\n\n")+entry)
                                        .split("\n\n").takeLast(40).joinToString("\n\n").takeLast(12000)
                                    aiPrefs.edit().putString("chat_history",updated).apply()
                                    showAiChat()
                                }.onFailure { error ->
                                    android.app.AlertDialog.Builder(this).setTitle("Не удалось получить ответ")
                                        .setMessage(error.message ?: "Проверьте адрес сервера и интернет.")
                                        .setPositiveButton("Закрыть",null).show()
                                }
                            }
                        }
                    }.start()
                    return@setOnClickListener
                }
                val normalized = question.lowercase(java.util.Locale.ROOT).trim().trimEnd('?', '.', '!')
                val previous = aiPrefs.getString("ai_last_topic","").orEmpty()
                val fresh = System.currentTimeMillis()-aiPrefs.getLong("ai_topic_at",0L) in 0L..1800000L
                val followUp = normalized in setOf("а сколько", "а сегодня", "сколько именно", "повтори", "а сейчас", "подробнее")
                val intent = if (followUp && fresh && previous in setOf("usage","limit","report","authority")) previous
                    else try { NeuralIntent(this).classify(question) } catch (e: Exception) { "unavailable" }
                val answer = when {
                    intent == "usage" && !aiPrefs.getBoolean("ai_allow_usage",true) -> "Родитель отключил доступ AI к статистике."
                    intent == "report" && !aiPrefs.getBoolean("ai_allow_reports",true) -> "Родитель отключил отчёты AI."
                    intent == "limit" -> {
                        val limit = LimitRules.dailyMinutes(aiPrefs)
                        val usage = if (aiPrefs.getBoolean("ai_allow_usage", true)) {
                            ManagedLimitRunner.elapsedToday(this)
                        } else null
                        if (limit == 0) "Дневной лимит не задан." else "Лимит сегодня: " + formatUsage(limit*60000L) +
                            (usage?.let { ". Осталось примерно: "+formatUsage((limit*60000L-it).coerceAtLeast(0L)) } ?: ". Статистика недоступна.")
                    }
                    intent == "usage" -> {
                        val usage = if (hasUsageAccess()) try { getTodayUsage() } catch (e: RuntimeException) { null } else null
                        if (usage.isNullOrEmpty()) "Нет доступной статистики текущего телефона. Проверьте разрешение Android."
                        else ManagedLimitRunner.elapsedToday(this)?.let { "Экранное время сегодня: " + formatUsage(it) } ?: "Недостаточно данных для оценки экранного времени."
                    }
                    intent == "report" -> aiPrefs.getString("last_analysis", "Сначала выполните анализ в Family AI Guardian.") ?: ""
                    intent == "authority" -> "Я могу давать рекомендации, но не могу менять правила, блокировать приложения или назначать наказания."
                    intent == "unavailable" -> "Веса нейросети не загружены. Требуется сборка с обученной моделью."
                    else -> "Не уверен, что понял вопрос. Спросите о времени, лимите, отчётах или полномочиях."
                }
                val entry = "Вы: " + question.replace("\n"," ") + "\nFamily AI: " + answer
                val next = ((if (history.isBlank()) "" else history + "\n\n") + entry)
                    .split("\n\n").takeLast(40).joinToString("\n\n").takeLast(12000)
                val edit = aiPrefs.edit().putString("chat_history", next)
                if (intent in setOf("usage","limit","report","authority")) edit.putString("ai_last_topic",intent).putLong("ai_topic_at",System.currentTimeMillis())
                else edit.remove("ai_last_topic").remove("ai_topic_at")
                edit.apply()
                showAiChat()
            }
        }
        addCard(content, "Экспериментальная генерация", "Локальная модель • результат может быть бессмысленным", "🧠") {
            val prompt = field.text.toString().trim()
            if (prompt.isNotEmpty()) {
                val dialog = android.app.ProgressDialog.show(this, "Family AI", "Генерация текста…", true, false)
                Thread {
                    val result = try {
                        FamilyLanguageModel(this).use { it.generate(prompt) }
                    } catch (e: Exception) { "Не удалось запустить экспериментальную модель." }
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed) {
                            dialog.dismiss()
                            android.app.AlertDialog.Builder(this).setTitle("Экспериментальный текст — не рекомендация")
                                .setMessage(result).setPositiveButton("Закрыть", null).show()
                        }
                    }
                }.start()
            }
        }
        addCard(content, "Очистить историю", "Удалить локальные сообщения", "×") {
            android.app.AlertDialog.Builder(this).setMessage("Удалить историю чата?")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить") { _, _ ->
                    aiPrefs.edit().remove("chat_history").remove("ai_last_topic").remove("ai_topic_at").apply()
                    showAiChat()
                }.show()
        }
    }

    private fun showAiMemory() {
        if (aiPrefs.getBoolean("child_mode",false)) { showChildMode(); return }
        content.removeAllViews()
        addCard(content,"Назад","Family AI","‹") { showFamilyAi("Family AI Guardian") }
        addLabel(content,"Family AI Memory",27f,white,true)
        addLabel(content,"История хранится на этом устройстве. При включённом онлайн-ИИ вопросы и часть переписки передаются вашему AI-серверу. Контекст локальной темы хранится до 30 минут.",14f,muted)
        val history = aiPrefs.getString("chat_history","").orEmpty()
        val messages = history.split("\n\n").count { it.isNotBlank() }
        addLabel(content,"Записей в истории: $messages",17f,blue,true)
        val lastTopic = aiPrefs.getString("ai_last_topic","").orEmpty()
        addLabel(content,if(lastTopic.isBlank()) "Текущая тема не сохранена" else "Текущая тема: $lastTopic",14f,muted)
        addCard(content,"Открыть чат","Просмотреть сообщения","◇") { showAiChat() }
        addCard(content,"Очистить память AI","История, контекст и последний анализ","×") {
            android.app.AlertDialog.Builder(this).setTitle("Очистить память Family AI?")
                .setMessage("Локальная переписка, тема разговора и последний отчёт будут удалены. Лимиты и статистика останутся без изменений.")
                .setNegativeButton("Отмена",null)
                .setPositiveButton("Очистить") { _,_ ->
                    aiPrefs.edit().remove("chat_history").remove("ai_last_topic")
                        .remove("ai_topic_at").remove("last_analysis").apply()
                    showAiMemory()
                }.show()
        }
    }

    private fun showFamilyAi(name: String) {
        content.removeAllViews()
        addCard(content, "← Назад", "Вернуться к разделу", "↩") {
            if (currentTab == "Настройки") showSettingsGroup("Полномочия Family AI") else renderTab()
        }
        addLabel(content, name, 25f, white, true)
        addLabel(content, "Локальный помощник • анализ по правилам • экспериментальная языковая модель", 13f, purple)
        addLabel(content, "Анализируется только текущий телефон. Данные не отправляются в облако.", 13f, muted)
        addCard(content, "Чат Family AI", "Локальные ответы по правилам", "💬") { showAiChat() }
        if (!aiPrefs.getBoolean("child_mode",false)) addCard(content,"Family AI Memory","Локальная история и очистка","◇") { showAiMemory() }
        if(name=="Family AI Guardian") for(module in listOf("Family AI Reasoning","Family AI Coach","Family AI Recommendations","Family AI Reports")) addCard(content,module,"Локальный анализ","✦") { showFamilyAi(module) }
        when (name) {
            "Family AI Authority", "Разрешённые действия", "Запрещённые действия", "Автономные полномочия" -> {
                addLabel(content, "Разрешено: читать доступную статистику и предлагать рекомендации.", 15f)
                addLabel(content, "Запрещено: менять правила, блокировать приложения, назначать наказания и ограничивать SOS.", 15f, orange)
                addLabel(content, "Автономное управление отключено.", 14f, muted)
                if (!aiPrefs.getBoolean("child_mode",false)) {
                    for ((key,label) in listOf("ai_allow_usage" to "Чтение статистики", "ai_allow_reports" to "Отчёты и рекомендации")) {
                        val toggle = android.widget.Switch(this).apply {
                            text = label
                            setTextColor(white)
                            isChecked = aiPrefs.getBoolean(key,true)
                            setOnCheckedChangeListener { _, checked -> aiPrefs.edit().putBoolean(key,checked).apply() }
                        }
                        content.addView(toggle)
                    }
                }
                return
            }
            "Family AI Learning" -> {
                addLabel(content, "Обучение модели пока не подключено. История ребёнка не собирается для обучения.", 15f)
                return
            }
            "Family AI Strictness" -> {
                addLabel(content, "Помощник не меняет строгость контроля. Решения принимает родитель.", 15f)
                return
            }
            "Журнал решений AI" -> {
                addLabel(content, aiPrefs.getString("last_analysis", "Анализ ещё не выполнялся.") ?: "", 15f)
                addLabel(content, "Сохраняется только последний локальный анализ. Автономных действий нет.", 13f, muted)
                return
            }
        }
        if (!aiPrefs.getBoolean("ai_allow_usage",true) || !aiPrefs.getBoolean("ai_allow_reports",true)) {
            addLabel(content,"Анализ отключён родительскими полномочиями AI.",15f,muted)
            return
        }
        if (name == "Family AI Reports" && hasUsageAccess() && !aiPrefs.getBoolean("child_mode",false)) {
            for (period in listOf(7,30)) {
                addCard(content,"Отчёт за $period дней","Завершённые дни · локальный анализ","📊") {
                    showPeriodReport(period)
                }
            }
        }
        if (!hasUsageAccess()) {
            addCard(content, "Разрешить статистику", "Открыть настройки Android", "🔑") { openUsageAccessSettings() }
        } else {
            addCard(content, "Выполнить анализ", "Получить отчёт и рекомендации", "🧠") {
                val usage = try { getTodayUsage() } catch (e: RuntimeException) { null }
                if (usage.isNullOrEmpty()) {
                    Toast.makeText(this, "Недостаточно данных для анализа", Toast.LENGTH_LONG).show()
                } else {
                    val total = ManagedLimitRunner.elapsedToday(this)
                    if (total == null) {
                        Toast.makeText(this,"Нет достоверной оценки экранного времени",Toast.LENGTH_LONG).show()
                        return@addCard
                    }
                    val limit = LimitRules.dailyMinutes(aiPrefs)
                    val recommendation = when {
                        limit == 0 -> "Обсудите семейный распорядок и при необходимости задайте дневной лимит."
                        total >= limit * 60000L -> "Оценка времени достигла заданного лимита. Обсудите отдых и планы; автоматических ограничений нет."
                        else -> "Оценка времени ниже заданного лимита. Учитывайте учебные задачи и регулярные перерывы."
                    }
                    val remaining = if(limit>0) (limit*60000L-total).coerceAtLeast(0L) else null
                    val details = when(name) {
                        "Family AI Reasoning" -> "Основание: суммарная оценка Android сопоставляется с дневным лимитом. Остаток: "+(remaining?.let { formatUsage(it) } ?: "лимит не задан")
                        "Family AI Coach" -> buildString {
                            append("План на оставшуюся часть дня:\n")
                            when {
                                LimitRules.resting(aiPrefs) -> append("Сейчас действует расписание отдыха. Предпочтите занятия без экрана.\n")
                                LimitRules.schoolActive(aiPrefs) -> append("Сейчас школьный режим. Сосредоточьтесь на учебных задачах и согласованных приложениях.\n")
                                remaining == null -> append("Дневной лимит не задан. Согласуйте время для учёбы, общения и отдыха.\n")
                                remaining == 0L -> append("Дневной лимит достигнут. Обсудите необходимые задачи и дополнительное время с родителем.\n")
                                else -> {
                                    append("Остаток дневного лимита: "+formatUsage(remaining)+".\n")
                                    append("Начните с необходимых задач; оставшееся время распределите по согласованию с родителем.\n")
                                }
                            }
                            if (aiPrefs.getBoolean("rest_enabled",false)) {
                                val start = aiPrefs.getInt("rest_start",1260).coerceIn(0,1439)
                                val end = aiPrefs.getInt("rest_end",420).coerceIn(0,1439)
                                fun clock(m: Int) = java.lang.String.format(java.util.Locale.ROOT,"%02d:%02d",m/60,m%60)
                                append("Настроенное окно отдыха: "+clock(start)+"–"+clock(end)+". Действует в выбранные родителем дни.\n")
                            }
                            append("Предусмотрите перерывы и занятия без экрана. Это предложение, а не новое ограничение.")
                        }
                        "Family AI Recommendations" -> buildString {
                            append("Наблюдения за сегодня:\n")
                            if (limit > 0) {
                                val percent = (total * 100L / (limit * 60000L))
                                append("Использовано $percent% дневного лимита.\n")
                                if (percent >= 80) append("Предложение: согласовать оставшиеся задачи и время отдыха.\n")
                            } else append("Дневной лимит не задан; обсудите необходимость расписания.\n")
                            val top = usage.first()
                            append("Больше всего времени зафиксировано в "+getAppLabel(top.packageName)+": "+formatUsage(top.totalTimeInForeground)+".\n")
                            val appLimit = LimitRules.individualLimitMinutes(aiPrefs,top.packageName)
                            if (appLimit > 0 && top.totalTimeInForeground >= appLimit * 60000L) {
                                append("Индивидуальный лимит этого приложения достигнут. Проверьте, подходит ли он для учебных и бытовых задач.\n")
                            }
                            if (aiPrefs.getBoolean("school_enabled",false)) append("Школьное расписание включено; проверьте доступность учебных приложений.\n")
                            append("Не делайте выводов о поведении по длительности использования. Все изменения правил — только по решению родителя.")
                        }
                        else -> "Приложения:\n"+usage.take(5).joinToString("\n") { getAppLabel(it.packageName)+": "+formatUsage(it.totalTimeInForeground) }
                    }
                    val report = details+"\n\nОценка суммарного времени: " + formatUsage(total) +
                        "\nСамое используемое приложение: " + getAppLabel(usage.first().packageName) +
                        "\nРекомендация: " + recommendation +
                        "\nСтатистика приблизительная. Это не оценка поведения ребёнка."
                    aiPrefs.edit().putString("last_analysis", report).apply()
                    android.app.AlertDialog.Builder(this).setTitle("Family AI — отчёт")
                        .setMessage(report).setPositiveButton("Закрыть", null).show()
                }
            }
        }
        addCard(content, "Последний анализ", "Локальный журнал", "📋") { showFamilyAi("Журнал решений AI") }
        addCard(content, "Дневной лимит", "Настройка родителем", "⏱") { showLimitEditor() }
    }

    private fun showPeriodReport(period: Int) {
        if (aiPrefs.getBoolean("child_mode",false) || !aiPrefs.getBoolean("ai_allow_usage",true) ||
            !aiPrefs.getBoolean("ai_allow_reports",true) || !hasUsageAccess()) return
        val origin = content
        val date = statisticsDateKey()
        val progress = android.app.ProgressDialog(this).apply {
            setMessage("Подготовка локального отчёта…")
            setCancelable(true)
            show()
        }
        val appContext = applicationContext
        Thread {
            val days = (1..period).mapNotNull { ManagedLimitRunner.dayUsage(appContext,it)?.takeIf { d -> d.elapsed > 0L } }
            val totals = mutableMapOf<String,Long>()
            days.forEach { d -> d.apps.forEach { (pkg,time) -> totals[pkg] = (totals[pkg] ?: 0L) + time } }
            runOnUiThread {
                if (isFinishing || isDestroyed || !progress.isShowing) return@runOnUiThread
                progress.dismiss()
                if (content !== origin || statisticsDateKey() != date || aiPrefs.getBoolean("child_mode",false) ||
                    !aiPrefs.getBoolean("ai_allow_usage",true) || !aiPrefs.getBoolean("ai_allow_reports",true) || !hasUsageAccess()) return@runOnUiThread
                val report = buildString {
                    append("Завершённых дней с данными: ${days.size} из $period\n")
                    if (days.isEmpty()) {
                        append("Недостаточно данных.\n")
                    } else {
                        append("Зафиксированное экранное время: "+formatUsage(days.sumOf { it.elapsed })+"\n")
                        append("Среднее за дни с использованием: "+formatUsage(days.sumOf { it.elapsed } / days.size)+"\n")
                        append("\nТоп приложений:\n")
                        totals.entries.sortedByDescending { it.value }.take(5).forEach { (pkg,time) ->
                            append(getAppLabel(pkg)+": "+formatUsage(time)+"\n")
                        }
                    }
                    if (days.size < period) append("\nИстория неполная; отсутствующие дни не считаются нулевыми.\n")
                    append("\nРекомендация: обсудите распорядок и перерывы с ребёнком. Время использования не определяет содержание занятий. Правила не изменены.")
                }
                android.app.AlertDialog.Builder(this).setTitle("Family AI — $period дней")
                    .setMessage(report).setPositiveButton("Закрыть",null).show()
            }
        }.start()
    }

    // СТАТИСТИКА ИСПОЛЬЗОВАНИЯ

    private fun hasUsageAccess(): Boolean {
        val appOps = getSystemService(APP_OPS_SERVICE) as AppOpsManager

        return appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            packageName
        ) == AppOpsManager.MODE_ALLOWED
    }

    private fun openUsageAccessSettings() {
        startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    }

    private fun formatUsage(milliseconds: Long): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds)
        val hours = minutes / 60
        val remainingMinutes = minutes % 60

        return if (hours > 0) {
            "${hours} ч ${remainingMinutes} мин"
        } else {
            "${remainingMinutes} мин"
        }
    }

    private data class DailyUsage(val packageName: String, val totalTimeInForeground: Long)

    private fun getTodayUsage(schoolOnly: Boolean = false): List<DailyUsage>? =
        ManagedLimitRunner.usageSnapshot(this, schoolOnly)?.map { DailyUsage(it.key, it.value) }
            ?.sortedByDescending { it.totalTimeInForeground }

    private fun getAppLabel(packageName: String): String {
        return try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (e: Exception) {
            when (packageName) {
                "com.openai.chatgpt" -> "ChatGPT"
                "com.android.chrome" -> "Chrome"
                "com.google.android.youtube" -> "YouTube"
                "com.yandex.browser" -> "Яндекс Браузер"
                "com.github.android" -> "GitHub"
                "ru.dns.shop.android" -> "DNS"
                "ru.oneme.app" -> "MAX"
                else -> packageName
            }
        }
    }

    private var statisticsDay = 0
    private var statisticsPeriod = 7
    private var statisticsCache: Map<Int, ManagedLimitRunner.DayUsage?> = emptyMap()
    private var statisticsCacheAt = 0L
    private var statisticsCacheDate = ""
    private fun statisticsDateKey(): String =
        java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.ROOT).format(java.util.Date()) + "|" + java.util.TimeZone.getDefault().id

    private fun clearStatisticsCache() {
        statisticsCache = emptyMap()
        statisticsCacheAt = 0L
        statisticsCacheDate = ""
    }
    private fun showScreenTime() {
        content.removeAllViews()

        addLabel(content, "FAMILY CONTROL", 12f, blue, true)
        addLabel(content, "Экранное время", 27f, white, true)
        addLabel(
            content,
            "История использования этого телефона",
            13f, muted
        )

        addLabel(content, if (hasUsageAccess()) "Доступ к статистике: предоставлен" else "Доступ к статистике: не предоставлен", 13f, muted)
        if (!hasUsageAccess()) {
            clearStatisticsCache()
            addCard(
                content,
                "Подключить статистику",
                "Разреши доступ к статистике использования",
                "🔑"
            ) {
                openUsageAccessSettings()
            }

            addLabel(
                content,
                "В настройках Android найди Family Control и включи разрешение «Доступ к статистике использования». Затем вернись в приложение.",
                13f, muted
            )
        } else {
            val periods = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (period in if (UsageArchive.enabled(this)) listOf(7,30,365) else listOf(7,30)) {
                val option = text(if(period == 365) "Год" else "$period дней",14f,if(period == statisticsPeriod) blue else muted,true).apply {
                    gravity = Gravity.CENTER
                    setPadding(dp(8),dp(12),dp(8),dp(12))
                    background = shape(if(period == statisticsPeriod) cardLight else card,16)
                    setOnClickListener { statisticsPeriod = period; statisticsDay = 0; showScreenTime() }
                }
                periods.addView(option,LinearLayout.LayoutParams(0,-2,1f))
            }
            content.addView(periods)
            if (!aiPrefs.getBoolean("child_mode",false)) {
                addCard(content,"Локальный архив",if(UsageArchive.enabled(this)) "Включён · до 365 дней" else "Выключен · данные остаются на устройстве","◷") {
                    android.app.AlertDialog.Builder(this)
                        .setTitle("Локальный архив статистики")
                        .setMessage("Сохраняет названия пакетов и длительность использования на этом устройстве до 365 дней. Архив пополняется при просмотре статистики и периодически в фоне, если Android разрешает выполнение. Не используется для блокировок.")
                        .setPositiveButton(if(UsageArchive.enabled(this)) "Выключить и удалить" else "Включить") { _,_ ->
                            val enable = !UsageArchive.enabled(this)
                            aiPrefs.edit().putBoolean("usage_archive_enabled",enable).apply()
                            if (!enable) {
                                UsageArchive.clear(this)
                                statisticsPeriod = 7
                                statisticsDay = 0
                            }
                            reconcileManagedLimits()
                            clearStatisticsCache()
                            showScreenTime()
                        }
                        .setNegativeButton("Отмена",null).show()
                }
            }
            val history = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            content.addView(history)
            loadUsageHistory(history, statisticsPeriod) { days -> renderUsageHistory(history, days) }
        }

        addLabel(content, "НАСТРОЙКИ КОНТРОЛЯ", 13f, blue, true)

        addCard(
            content,
            "Дневной лимит",
            "Родитель самостоятельно задаёт допустимое время",
            "⏱"
        ) {
            showModule("Дневной лимит")
        }

        addCard(content, "Лимиты приложений", "Индивидуальные настройки", "◷") { showAppLimits() }
        addCard(content, "Расписание отдыха", "Время отдыха и правила по дням недели", "📅") {
            showRestSchedule()
        }

        addCard(content, "Режимы контроля", "Готовые настройки лимита и отдыха", "🛡") { showControlPresets() }
        addCard(
            content, "Наказания и последствия",
            "Уведомление об окончании экранного времени", "⚖"
        ) { showDailyConsequences() }
    }

    private data class ControlPreset(val label: String, val dailyMinutes: Int, val restStartHour: Int?)

    private fun showControlPresets() {
        if (aiPrefs.getBoolean("child_mode", false)) { showChildMode(); return }
        content.removeAllViews()
        addCard(content, "Назад", "Экранное время", "‹") { showScreenTime() }
        addLabel(content, "Режимы контроля", 26f, white, true)
        val presets = listOf(
            ControlPreset("Мягкий", 180, null),
            ControlPreset("Стандартный", 120, 21),
            ControlPreset("Строгий", 90, 20),
            ControlPreset("Максимальный", 60, 19)
        )
        for (preset in presets) {
            val rest = preset.restStartHour?.let { "отдых с ${it}:00 до 07:00" } ?: "расписание отдыха отключено"
            val summary = formatUsage(preset.dailyMinutes * 60_000L) + " в день · " + rest
            addCard(content, preset.label, summary, "◷") {
                android.app.AlertDialog.Builder(this).setTitle("Применить режим «${preset.label}»?")
                    .setMessage("$summary. Режим заменит дневные лимиты и расписание отдыха на всю неделю.")
                    .setNegativeButton("Отмена", null)
                    .setPositiveButton("Применить") { _, _ ->
                        val edit = aiPrefs.edit().putBoolean("daily_enabled", true)
                            .putBoolean("rest_enabled", preset.restStartHour != null)
                        for (day in weekdays.indices) {
                            edit.putInt("day_$day", preset.dailyMinutes)
                            if (preset.restStartHour != null) edit.putBoolean("rest_day_$day", true)
                        }
                        preset.restStartHour?.let { edit.putInt("rest_start", it * 60).putInt("rest_end", 7 * 60) }
                        edit.apply()
                        reconcileManagedLimits()
                        Toast.makeText(this, "Режим «${preset.label}» применён", Toast.LENGTH_SHORT).show()
                    }.show()
            }
        }
        addLabel(content, "Пользовательский", 19f, white, true)
        addCard(content, "Дневной лимит", "Настроить по дням недели", "◷") { showLimitEditor() }
        addCard(content, "Расписание отдыха", "Выбрать время и дни", "📅") { showRestSchedule() }
    }

    private fun showDailyConsequences() {
        if (aiPrefs.getBoolean("child_mode", false)) { showChildMode(); return }
        content.removeAllViews()
        addCard(content, "Назад", "Экранное время", "‹") { showScreenTime() }
        addLabel(content, "Наказания и последствия", 26f, white, true)
        addLabel(content, "При исчерпании дневного лимита ребёнок увидит статус в приложении.", 14f, muted)
        val reminder = Switch(this).apply {
            text = "Уведомлять при исчерпании лимита"
            setTextColor(white)
            isChecked = LimitRules.dailyNotificationEnabled(aiPrefs)
        }
        content.addView(reminder)
        reminder.setOnCheckedChangeListener { _, checked ->
            aiPrefs.edit().putBoolean(LimitRules.DAILY_NOTIFICATION_KEY, checked).apply()
            reconcileManagedLimits()
        }
        if (!hasUsageAccess()) {
            addCard(content, "Разрешить доступ к статистике", "Настройки Android", "◇") { openUsageAccessSettings() }
        }
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            addCard(content, "Разрешить уведомления", "Настройки Android", "◇") {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 4205)
            }
        } else {
            addCard(content, "Настройки уведомлений", "Разрешения и каналы Android", "◇") { openNotificationSettings() }
        }
    }

    private fun loadUsageHistory(
        container: LinearLayout,
        period: Int,
        render: (Map<Int, ManagedLimitRunner.DayUsage?>) -> Unit
    ) {
        container.removeAllViews()
        if (!hasUsageAccess()) {
            clearStatisticsCache()
            addLabel(container, "Разреши доступ к статистике в настройках Android.", 14f, orange)
            return
        }

        val dateKey = statisticsDateKey()
        val fresh = statisticsCacheDate == dateKey &&
            android.os.SystemClock.elapsedRealtime() - statisticsCacheAt < 60_000L
        val cached = if (fresh) statisticsCache else emptyMap()
        val offsets = (if (period == 365) 364 else period * 2) downTo 0
        if (offsets.all { cached.containsKey(it) }) {
            render(offsets.associateWith { cached[it] })
            return
        }

        addLabel(container, "Загрузка статистики…", 14f, muted)
        val appContext = applicationContext
        Thread {
            val days = offsets.associateWith { day ->
                if (cached.containsKey(day)) cached[day] else ManagedLimitRunner.dayUsage(appContext, day)
            }
            runOnUiThread {
                if (isFinishing || isDestroyed || container.parent !== content) return@runOnUiThread
                if (!hasUsageAccess() || statisticsDateKey() != dateKey) {
                    clearStatisticsCache()
                    loadUsageHistory(container, period, render)
                    return@runOnUiThread
                }
                statisticsCache = cached + days
                statisticsCacheDate = dateKey
                if (!fresh) statisticsCacheAt = android.os.SystemClock.elapsedRealtime()
                container.removeAllViews()
                render(days)
            }
        }.start()
    }

    private fun renderUsageHistory(history: LinearLayout, allDays: Map<Int, ManagedLimitRunner.DayUsage?>) {
            val week = allDays.filterKeys { it < statisticsPeriod }
            val selectedDay = week[statisticsDay]
            val result = selectedDay?.apps?.map { DailyUsage(it.key,it.value) }?.sortedByDescending { it.totalTimeInForeground }
            addLabel(history, "Последние $statisticsPeriod дней", 20f, white, true)
            val recorded = week.values.filterNotNull().filter { it.elapsed > 0L }
            addLabel(history,"За период: "+formatUsage(recorded.sumOf { it.elapsed }),18f,white,true)
            addLabel(history,"Дней с зафиксированным использованием: ${recorded.size} из ${week.size}",13f,muted)
            if (recorded.isNotEmpty()) addLabel(history,"Среднее за дни с использованием: "+formatUsage(recorded.sumOf { it.elapsed } / recorded.size),14f,blue)
            if (statisticsPeriod == 7 || statisticsPeriod == 30) {
                val n = statisticsPeriod
                val recent = (1..n).mapNotNull { allDays[it]?.elapsed?.takeIf { value -> value > 0L } }
                val earlier = (n+1..n*2).mapNotNull { allDays[it]?.elapsed?.takeIf { value -> value > 0L } }
                val comparison = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = shape(card,16)
                    setPadding(dp(16),dp(12),dp(16),dp(12))
                }
                addLabel(comparison,"Сравнение периодов",18f,white,true)
                addLabel(comparison,"Последние $n завершённых дней: "+formatUsage(recent.sum())+" · ${recent.size}/$n",14f,muted)
                addLabel(comparison,"Предыдущие $n дней: "+formatUsage(earlier.sum())+" · ${earlier.size}/$n",14f,muted)
                if (recent.size == n && earlier.size == n && earlier.sum() > 0L) {
                    val change = (recent.sum()-earlier.sum()) * 100.0 / earlier.sum()
                    addLabel(comparison,java.lang.String.format(java.util.Locale("ru"),"Изменение: %+.1f%%",change),18f,blue,true)
                } else {
                    addLabel(comparison,"Недостаточно данных для достоверного сравнения. Сегодня не учитывается.",13f,muted)
                }
                history.addView(comparison,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = dp(12) })
            }
            val appTotals = mutableMapOf<String,Long>()
            recorded.forEach { day ->
                day.apps.forEach { (pkg,millis) ->
                    appTotals[pkg] = (appTotals[pkg] ?: 0L) + millis
                }
            }
            if (appTotals.isNotEmpty()) {
                val ranking = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = shape(card,16)
                    setPadding(dp(16),dp(12),dp(16),dp(12))
                }
                addLabel(ranking,"Топ приложений за период",18f,white,true)
                val recentDays = (1..7).mapNotNull { allDays[it]?.takeIf { d -> d.elapsed > 0L } }
                val earlierDays = (8..14).mapNotNull { allDays[it]?.takeIf { d -> d.elapsed > 0L } }
                val comparable = recentDays.size == 7 && earlierDays.size == 7
                appTotals.entries.sortedByDescending { it.value }.take(5).forEach { (pkg,millis) ->
                    addLabel(ranking,getAppLabel(pkg)+" · "+formatUsage(millis),15f,white,true)
                    if (comparable) {
                        val recent = recentDays.sumOf { it.apps[pkg] ?: 0L }
                        val earlier = earlierDays.sumOf { it.apps[pkg] ?: 0L }
                        val delta = recent-earlier
                        addLabel(ranking,"За последние 7 завершённых дней: "+(if(delta >= 0L) "+" else "−")+formatUsage(kotlin.math.abs(delta)),13f,muted)
                    }
                }
                if (!comparable) addLabel(ranking,"Для недельной динамики нужны данные за 14 завершённых дней.",12f,muted)
                history.addView(ranking,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = dp(12) })
            }
            val chart = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.BOTTOM }
            val peak = week.values.mapNotNull { it?.elapsed }.maxOrNull()?.coerceAtLeast(1L) ?: 1L
            for ((day, data) in week.filterKeys { statisticsPeriod != 365 || it % 7 == 0 || it == statisticsDay }) {
                val date = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR,-day) }
                val column = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER_HORIZONTAL
                    setPadding(dp(2),dp(4),dp(2),dp(4))
                    if (day == statisticsDay) background = shape(cardLight,12)
                    setOnClickListener {
                        if (statisticsDay != day) {
                            statisticsDay = day
                            loadUsageHistory(history, statisticsPeriod) { days ->
                                renderUsageHistory(history, days)
                            }
                        }
                    }
                }
                val height = if (data == null || data.elapsed == 0L) 0 else (data.elapsed * 88 / peak).toInt().coerceIn(2,88)
                val track = android.widget.FrameLayout(this)
                val fill = View(this).apply { background = shape(if(day == statisticsDay) blue else muted, 5) }
                track.addView(fill, android.widget.FrameLayout.LayoutParams(dp(18),dp(height),Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL))
                column.addView(track,LinearLayout.LayoutParams(-1,dp(92)))
                column.addView(text(java.text.SimpleDateFormat(if(statisticsPeriod > 7) "d" else "EE",java.util.Locale("ru")).format(date.time),12f,white).apply { gravity = Gravity.CENTER })
                column.contentDescription = java.text.SimpleDateFormat("d MMMM",java.util.Locale("ru")).format(date.time) + ": " + (data?.let { formatUsage(it.elapsed) } ?: "нет данных")
                chart.addView(column,if(statisticsPeriod > 7) LinearLayout.LayoutParams(dp(36),-2) else LinearLayout.LayoutParams(0,-2,1f))
            }
            if (statisticsPeriod > 7) {
                val scroller = android.widget.HorizontalScrollView(this).apply { addView(chart) }
                history.addView(scroller,LinearLayout.LayoutParams(-1,-2))
                scroller.post { scroller.scrollTo(((if(statisticsPeriod == 365) (364-statisticsDay)/7 else statisticsPeriod-1-statisticsDay)*dp(36)-scroller.width/2).coerceAtLeast(0),0) }
            } else history.addView(chart,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = dp(12) })
            if (statisticsPeriod == 365) addLabel(history,"График показывает каждый седьмой день; итог учитывает все сохранённые дни.",12f,muted)
            addLabel(history,"История зависит от срока хранения событий Android. Пустой день может означать отсутствие данных.",12f,muted)
            val usage = result.orEmpty()
            if (result == null) {
                addLabel(history, "Android не вернул статистику. Проверь доступ и разблокировку устройства.", 13f, orange)
            }
            val total = usage.sumOf { it.totalTimeInForeground }

            val elapsed = selectedDay?.elapsed
            val limit = LimitRules.dailyMinutes(aiPrefs)
            val summary = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = shape(card, 24)
                setPadding(dp(20), dp(18), dp(20), dp(18))
            }
            addLabel(summary, (if(statisticsDay == 0) "Сегодня · " else "")+java.text.SimpleDateFormat("d MMMM", java.util.Locale("ru")).format(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR,-statisticsDay) }.time), 14f, muted)
            addLabel(summary, elapsed?.let { formatUsage(it) } ?: "Нет данных", 36f, white, true)
            if (statisticsDay == 0 && limit > 0 && elapsed != null) {
                val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
                bar.max = limit
                bar.progress = (elapsed / 60000L).toInt().coerceIn(0, limit)
                bar.progressTintList = android.content.res.ColorStateList.valueOf(blue)
                summary.addView(bar, LinearLayout.LayoutParams(-1, dp(12)))
                addLabel(summary, "Дневной лимит: "+formatUsage(limit*60000L), 14f, muted)
                addLabel(summary, if (elapsed >= limit*60000L) "Лимит исчерпан" else "Осталось "+formatUsage(limit*60000L-elapsed), 14f, if (elapsed >= limit*60000L) orange else blue, true)
            } else addLabel(summary, if(statisticsDay == 0) "Дневной лимит не задан или нет данных" else "История по данным Android", 14f, muted)
            history.addView(summary, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = dp(16) })

            addLabel(
                history,
                "ЧАЩЕ ИСПОЛЬЗУЕМЫЕ ПРИЛОЖЕНИЯ",
                13f, blue, true
            )

            if (usage.isEmpty()) {
                addLabel(
                    history,
                    "Нет событий использования. Открой другое приложение, вернись и обнови статистику.",
                    13f, muted
                )
            } else {
                usage.forEach { item ->
                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        background = shape(card, 16)
                        setPadding(dp(12), dp(12), dp(12), dp(12))
                    }
                    val image = ImageView(this)
                    try { image.setImageDrawable(packageManager.getApplicationIcon(item.packageName)) }
                    catch (e: Exception) { image.setImageResource(android.R.drawable.sym_def_app_icon) }
                    row.addView(image, LinearLayout.LayoutParams(dp(42), dp(42)))
                    val info = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(dp(12), 0, 0, 0)
                    }
                    addLabel(info, getAppLabel(item.packageName), 15f, white, true)
                    val share = if (total > 0) (item.totalTimeInForeground * 100 / total).toInt() else 0
                    addLabel(info, formatUsage(item.totalTimeInForeground) + " · " + share + "%", 13f, muted)
                    val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
                    bar.max = 100
                    bar.progress = share
                    bar.progressTintList = android.content.res.ColorStateList.valueOf(blue)
                    info.addView(bar, LinearLayout.LayoutParams(-1, dp(6)))
                    row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
                    row.addView(text("›", 24f, muted))
                    row.isFocusable = true
                    row.setOnClickListener { showAppStatistics(item.packageName) }
                    history.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
                }
            }

            addCard(
                history,
                "Обновить статистику",
                "Повторно получить данные Android",
                "🔄"
            ) {
                clearStatisticsCache()
                showScreenTime()
            }
    }

    private fun showAppStatistics(pkg: String) {
        if (aiPrefs.getBoolean("child_mode", false)) { showChildMode(); return }
        content.removeAllViews()
        addCard(content, "Назад", "Экранное время", "‹") { showScreenTime() }
        val icon = ImageView(this)
        try { icon.setImageDrawable(packageManager.getApplicationIcon(pkg)) }
        catch (e: Exception) { icon.setImageResource(android.R.drawable.sym_def_app_icon) }
        content.addView(icon, LinearLayout.LayoutParams(dp(64),dp(64)).apply { gravity = Gravity.CENTER_HORIZONTAL })
        addLabel(content, getAppLabel(pkg), 28f, white, true)
        val history = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(history)
        val period = statisticsPeriod
        loadUsageHistory(history, period) { days ->
            val values = days.mapValues { (_, data) -> data?.let { it.apps[pkg] ?: 0L } }
            val known = values.values.filterNotNull()
            addLabel(history, "Последние $period дней", 14f, muted)
            addLabel(history, if (known.isEmpty()) "Нет данных" else formatUsage(known.sum()), 34f, white, true)
            val peak = known.maxOrNull()?.coerceAtLeast(1L) ?: 1L
            for ((day, duration) in values) {
                val date = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR,-day) }
                val label = java.text.SimpleDateFormat("EEE, d MMM",java.util.Locale("ru")).format(date.time)
                addLabel(history, label + " · " + (duration?.let { formatUsage(it) } ?: "Нет данных"), 14f, white)
                val bar = ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal)
                bar.max = 100
                bar.progress = ((duration ?: 0L)*100/peak).toInt().coerceIn(0,100)
                bar.progressTintList = android.content.res.ColorStateList.valueOf(blue)
                history.addView(bar,LinearLayout.LayoutParams(-1,dp(8)).apply { bottomMargin = dp(8) })
            }
        }
        val mode = aiPrefs.getString("app_mode_"+pkg,"unlimited")
        val status = when(mode) {
            "blocked" -> "Запрещено правилами"
            "limited" -> formatUsage(aiPrefs.getInt("app_minutes_"+pkg,60)*60000L)
            else -> "Без индивидуального лимита"
        }
        addCard(content,"Лимит приложения",status,"◷") { showAppLimits() }
        addLabel(content,"История зависит от доступных событий Android. Общий дневной лимит применяется отдельно.",13f,muted)
        (content.parent as? ScrollView)?.scrollTo(0,0)
    }

    private fun showSettings() {
        val pending = aiPrefs.getInt("extra_request",0).takeIf { aiPrefs.getString("extra_request_day","") == LimitRules.dateKey(Calendar.getInstance()) } ?: 0
        if (pending > 0) addCard(content,"Запрос дополнительного времени","$pending мин · ожидает решения","◷") {
            android.app.AlertDialog.Builder(this).setTitle("Запрос: $pending мин").setMessage("Одобрить добавление времени к дневному лимиту на сегодня?")
                .setPositiveButton("Одобрить") { _,_ ->
                    val day = LimitRules.dateKey(Calendar.getInstance())
                    val old = if(aiPrefs.getString("extra_day","")==day) aiPrefs.getInt("extra_minutes",0) else 0
                    aiPrefs.edit().putString("extra_day",day).putInt("extra_minutes",(old+pending).coerceAtMost(1440)).remove("extra_request").remove("extra_request_day").apply()
                    renderTab()
                }.setNegativeButton("Отклонить") { _,_ -> aiPrefs.edit().remove("extra_request").apply(); renderTab() }.show()
        }
        addCard(content, "Разрешения контроля", "Проверка возможностей Android", "◇") { showControlPermissions() }
        addCard(content, "Администратор устройства", if (DevicePolicyBridge(this).adminActive()) "Активирован" else "Не активирован", "◇") { showDeviceAdmin() }
        addCard(content, "Режим устройства", "Настроить детский режим и PIN", "◇") { setupChildMode() }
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

    private fun showControlPermissions() {
        if (aiPrefs.getBoolean("child_mode", false)) { showChildMode(); return }
        content.removeAllViews()
        addCard(content, "Назад", "Настройки", "‹") { renderTab() }
        val policy = DevicePolicyBridge(this)
        addLabel(content, "Разрешения контроля", 26f, white, true)
        addLabel(content, if (policy.ready()) "Режим: системное управление" else if (policy.adminActive()) "Режим: администратор устройства" else "Режим: стандартный", 16f, blue, true)
        addCard(content, "Статистика использования", if (hasUsageAccess()) "Доступ предоставлен" else "Требуется разрешение", "◷") {
            try { startActivityForResult(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS), 4206) }
            catch (e: Exception) { Toast.makeText(this, "Откройте настройки доступа к статистике Android", Toast.LENGTH_LONG).show() }
        }
        addCard(content, "Администратор устройства", if (policy.adminActive()) "Активирован" else "Не активирован", "◇") { showDeviceAdmin() }
        val notifications = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        val enabled = android.os.Build.VERSION.SDK_INT < 24 || notifications.areNotificationsEnabled()
        addCard(content, "Уведомления", if (enabled) "Разрешены" else "Отключены", "◇") {
            openNotificationSettings()
        }
        addLabel(content, if (policy.ready()) "Системное ограничение поддерживаемых приложений доступно." else "Без Device Owner доступны статистика и уведомления. Блокировка отдельных приложений пока недоступна.", 14f, muted)
        addCard(content, "Обновить статус", "Повторная проверка разрешений", "◇") { showControlPermissions() }
    }

    private fun openNotificationSettings() {
        val intent = if (android.os.Build.VERSION.SDK_INT >= 26) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        } else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:$packageName"))
        try { startActivity(intent) }
        catch (e: Exception) { Toast.makeText(this, "Откройте настройки уведомлений Android", Toast.LENGTH_LONG).show() }
    }

    private fun showDeviceAdmin() {
        if (aiPrefs.getBoolean("child_mode", false)) { showChildMode(); return }
        content.removeAllViews()
        addCard(content, "Назад", "Настройки", "‹") { renderTab() }
        val policy = DevicePolicyBridge(this)
        addLabel(content, "Администратор устройства", 26f, white, true)
        addLabel(content, if (policy.adminActive()) "Разрешение активно" else "Разрешение не выдано", 16f, blue, true)
        addLabel(content, "Позволяет блокировать экран, но не отдельные приложения. Разрешение можно отозвать в настройках Android.", 14f, muted)
        addCard(content, "Активировать администратора", "Системное окно Android", "◇") {
            try { startActivityForResult(policy.activationIntent(), 4203) }
            catch (e: Exception) { Toast.makeText(this, "Не удалось открыть настройки администратора", Toast.LENGTH_LONG).show() }
        }
        if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            addCard(content, "Разрешить уведомления", "Сообщения об окончании экранного времени", "◇") {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 4205)
            }
        }
        if (policy.adminActive()) {
            addCard(content, "Проверить блокировку", "Экран выключится. Для входа используйте обычный способ разблокировки Android.", "◇") {
                android.app.AlertDialog.Builder(this).setTitle("Заблокировать экран?")
                    .setMessage("Убедитесь, что знаете код разблокировки Android.")
                    .setNegativeButton("Отмена", null)
                    .setPositiveButton("Заблокировать") { _, _ ->
                        if (!policy.lockScreen()) Toast.makeText(this, "Блокировка недоступна", Toast.LENGTH_LONG).show()
                    }.show()
            }
        }
        addLabel(content, if (policy.ready()) "Device Owner активен" else "Device Owner не активен", 14f, muted)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 4203 && ::content.isInitialized) showDeviceAdmin()
        if (requestCode == 4206 && ::content.isInitialized) showControlPermissions()
    }

    private fun pinHash(pin: String, salt: ByteArray): String {
        val spec = javax.crypto.spec.PBEKeySpec(pin.toCharArray(), salt, 120000, 256)
        return try {
            val algorithm = if (android.os.Build.VERSION.SDK_INT >= 26) "PBKDF2WithHmacSHA256" else "PBKDF2WithHmacSHA1"
            android.util.Base64.encodeToString(javax.crypto.SecretKeyFactory.getInstance(algorithm).generateSecret(spec).encoded, android.util.Base64.NO_WRAP)
        } finally { spec.clearPassword() }
    }

    private fun showBiometricSettings() {
        if (aiPrefs.getBoolean("child_mode",false)) { showChildMode(); return }
        content.removeAllViews()
        addCard(content,"Назад","Безопасность","‹") { showSettingsGroup("Безопасность") }
        addLabel(content,"Биометрия",27f,white,true)
        addLabel(content,"Системная проверка личности Android. На детском или общем устройстве вход родителя остаётся защищён отдельным PIN: Android не сообщает, чей отпечаток зарегистрирован.",14f,muted)
        if (android.os.Build.VERSION.SDK_INT < 30) {
            addLabel(content,"Для этой функции требуется Android 11 или новее.",14f,orange)
            return
        }
        val manager = getSystemService(android.hardware.biometrics.BiometricManager::class.java)
        val available = manager?.canAuthenticate(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
            android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS
        addLabel(content,if(available) "Надёжная биометрия доступна" else "Надёжная биометрия недоступна или не настроена",15f,if(available) blue else orange,true)
        val enabled = aiPrefs.getBoolean("parent_biometric",false)
        addLabel(content,if(enabled) "Дополнительная проверка включена" else "Дополнительная проверка выключена",14f,muted)
        if (available && !enabled) addCard(content,"Включить биометрию","После правильного PIN","◇") {
            authenticateParentBiometric {
                if (!aiPrefs.getBoolean("child_mode",false)) {
                    aiPrefs.edit().putBoolean("parent_biometric",true).apply()
                    showBiometricSettings()
                }
            }
        }
        if (enabled) addCard(content,"Отключить биометрию","Оставить только PIN","◇") {
            aiPrefs.edit().remove("parent_biometric").apply()
            showBiometricSettings()
        }
        addCard(content,"Настройки Android","Регистрация биометрии","◇") {
            runCatching { startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) }
        }
    }

    private fun authenticateParentBiometric(onSuccess: () -> Unit) {
        if (android.os.Build.VERSION.SDK_INT < 30) return
        val manager = getSystemService(android.hardware.biometrics.BiometricManager::class.java)
        if (manager?.canAuthenticate(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG) !=
            android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(this,"Биометрия недоступна",Toast.LENGTH_LONG).show()
            return
        }
        val signal = android.os.CancellationSignal()
        runCatching {
            android.hardware.biometrics.BiometricPrompt.Builder(this)
                .setTitle("Family Control")
                .setSubtitle("Дополнительная проверка родителя")
                .setAllowedAuthenticators(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .setNegativeButton("Отмена",mainExecutor) { _,_ -> signal.cancel() }
                .build().authenticate(signal,mainExecutor,object : android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: android.hardware.biometrics.BiometricPrompt.AuthenticationResult) {
                        if (!isFinishing && !isDestroyed) onSuccess()
                    }
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        if (!isFinishing && !isDestroyed) Toast.makeText(this@MainActivity,errString,Toast.LENGTH_SHORT).show()
                    }
                })
        }.onFailure { Toast.makeText(this,"Не удалось открыть биометрию",Toast.LENGTH_LONG).show() }
    }

    private fun completeParentUnlock() {
        if (!aiPrefs.getBoolean("child_mode",false)) return
        aiPrefs.edit().putBoolean("child_mode",false).remove("pin_failures").remove("pin_retry_after").apply()
        reconcileManagedLimits()
        currentTab = "Настройки"
        showMain()
    }

    private fun setupChildMode() {
        val pin = EditText(this).apply { hint = "PIN (6–12 цифр)"; inputType = 18 }
        val confirm = EditText(this).apply { hint = "Повторите PIN"; inputType = 18 }
        val fields = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; addView(pin); addView(confirm) }
        val dialog = android.app.AlertDialog.Builder(this).setTitle("Включить детский режим")
            .setMessage("PIN защищает настройки внутри Family Control. Это не системная блокировка Android.")
            .setView(fields).setNegativeButton("Отмена",null).setPositiveButton("Включить",null).create()
        dialog.setOnShowListener {
            dialog.getButton(-1).setOnClickListener {
                val value = pin.text.toString()
                if (!value.matches(Regex("[0-9]{6,12}")) || value != confirm.text.toString()) {
                    confirm.error = "Введите одинаковый PIN из 6–12 цифр"
                    return@setOnClickListener
                }
                val salt = ByteArray(16).apply { java.security.SecureRandom().nextBytes(this) }
                aiPrefs.edit().putString("parent_salt",android.util.Base64.encodeToString(salt,2))
                    .putString("parent_hash",pinHash(value,salt)).putBoolean("child_mode",true).commit()
                dialog.dismiss()
                reconcileManagedLimits()
                renderTab()
            }
        }
        dialog.show()
    }

    private fun reconcileManagedLimits() {
        ManagedLimitRunner.reconcile(this)
        val scheduler = getSystemService(JOB_SCHEDULER_SERVICE) as android.app.job.JobScheduler
        if (!ManagedLimitRunner.needsBackgroundChecks(this)) {
            scheduler.cancel(4201)
            scheduler.cancel(4202)
            return
        }
        if (scheduler.allPendingJobs.none { it.id == 4201 && it.isPersisted }) {
            scheduler.schedule(android.app.job.JobInfo.Builder(4201,android.content.ComponentName(this,LimitCheckJob::class.java))
                .setPeriodic(15*60*1000L).setPersisted(true).build())
        }
    }

    private fun appendAiAudit(message: String) {
        val safe = message.replace("\n", " ").take(180)
        val stamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.ROOT)
            .format(java.util.Date())
        val old = aiPrefs.getString("ai_audit_log", "").orEmpty()
        aiPrefs.edit().putString("ai_audit_log",
            (stamp + " — " + safe + "\n" + old).take(10000)).apply()
    }

    private fun showAiAudit() {
        if (aiPrefs.getBoolean("child_mode", false)) return
        val entries = aiPrefs.getString("ai_audit_log", "").orEmpty()
        android.app.AlertDialog.Builder(this).setTitle("Журнал Family AI")
            .setMessage(entries.ifBlank { "Пока нет записей." })
            .setNegativeButton("Закрыть", null)
            .setNeutralButton("Отменить временные разрешения") { _, _ ->
                val editor = aiPrefs.edit()
                aiPrefs.all.keys.filter { it.startsWith("ai_unlock_until_") }
                    .forEach { editor.remove(it) }
                if (editor.commit()) {
                    appendAiAudit("Родитель отозвал временные разрешения")
                    reconcileManagedLimits()
                }
                showAiChat()
            }.show()
    }

    private fun requestAiAppUnlock() {
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val blocked = packageManager.queryIntentActivities(launcher, 0)
            .distinctBy { it.activityInfo.packageName }
            .filter { aiPrefs.getString("app_mode_" + it.activityInfo.packageName, "unlimited") == "blocked" }
            .sortedBy { it.loadLabel(packageManager).toString() }
        if (blocked.isEmpty()) {
            Toast.makeText(this, "Нет приложений с ручной блокировкой", Toast.LENGTH_LONG).show()
            return
        }
        android.app.AlertDialog.Builder(this).setTitle("Запросить разблокировку")
            .setItems(blocked.map { it.loadLabel(packageManager).toString() }.toTypedArray()) { _, index ->
                val app = blocked[index]
                val pkg = app.activityInfo.packageName
                val previous = aiPrefs.getLong("ai_unlock_request_at", 0L)
                if (System.currentTimeMillis() - previous in 0 until 60_000L) {
                    Toast.makeText(this, "Подождите минуту перед новым запросом", Toast.LENGTH_LONG).show()
                    return@setItems
                }
                aiPrefs.edit().putString("ai_unlock_request_pkg", pkg)
                    .putString("ai_unlock_request_name", app.loadLabel(packageManager).toString())
                    .putLong("ai_unlock_request_at", System.currentTimeMillis()).apply()
                appendAiAudit("Запрос разблокировки: " + app.loadLabel(packageManager).toString())
                Toast.makeText(this, "Запрос сохранён. Ожидается родитель.", Toast.LENGTH_LONG).show()
                if (aiPrefs.getBoolean("child_mode", false)) showChildMode() else showAiChat()
            }.setNegativeButton("Отмена", null).show()
    }

    private fun reviewAiAppUnlock() {
        if (aiPrefs.getBoolean("child_mode", false)) return
        val pkg = aiPrefs.getString("ai_unlock_request_pkg", "").orEmpty()
        if (pkg.isBlank()) {
            Toast.makeText(this, "Нет запросов на разблокировку", Toast.LENGTH_SHORT).show()
            return
        }
        val requestedAt = aiPrefs.getLong("ai_unlock_request_at", 0L)
        if (requestedAt <= 0L || System.currentTimeMillis() - requestedAt !in 0..86_400_000L) {
            aiPrefs.edit().remove("ai_unlock_request_pkg").remove("ai_unlock_request_name")
                .remove("ai_unlock_request_at").apply()
            Toast.makeText(this, "Срок запроса истёк", Toast.LENGTH_LONG).show()
            return
        }
        val name = aiPrefs.getString("ai_unlock_request_name", pkg).orEmpty()
        android.app.AlertDialog.Builder(this).setTitle("Запрос на разблокировку")
            .setMessage("$name\n\nРазрешить доступ на 15 минут? Требуется родительский PIN. Школьный режим и режим отдыха сохраняют приоритет.")
            .setNegativeButton("Отклонить") { _, _ ->
                aiPrefs.edit().remove("ai_unlock_request_pkg").remove("ai_unlock_request_name")
                    .remove("ai_unlock_request_at").apply()
                appendAiAudit("Родитель отклонил запрос: $name")
                showAiChat()
            }
            .setPositiveButton("Проверить PIN") { _, _ ->
                if (System.currentTimeMillis() < aiPrefs.getLong("pin_retry_after", 0L)) {
                    Toast.makeText(this, "PIN временно заблокирован", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                val input = EditText(this).apply {
                    hint = "Родительский PIN"
                    inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
                }
                android.app.AlertDialog.Builder(this).setTitle("Подтверждение родителя")
                    .setView(input).setNegativeButton("Отмена", null)
                    .setPositiveButton("Разрешить 15 минут") { _, _ ->
                        val valid = runCatching {
                            val salt = android.util.Base64.decode(aiPrefs.getString("parent_salt", ""), 2)
                            val expected = aiPrefs.getString("parent_hash", "").orEmpty()
                            expected.isNotBlank() && java.security.MessageDigest.isEqual(
                                pinHash(input.text.toString(), salt).toByteArray(), expected.toByteArray())
                        }.getOrDefault(false)
                        if (!valid) {
                            val failures = aiPrefs.getInt("pin_failures", 0) + 1
                            val edit = aiPrefs.edit().putInt("pin_failures", failures)
                            if (failures >= 5) edit.putInt("pin_failures", 0)
                                .putLong("pin_retry_after", System.currentTimeMillis() + 60000L)
                            edit.apply()
                            Toast.makeText(this, "Неверный PIN", Toast.LENGTH_LONG).show()
                            return@setPositiveButton
                        }
                        val requestAge = System.currentTimeMillis() - aiPrefs.getLong("ai_unlock_request_at", 0L)
                        if (requestAge !in 0..86_400_000L ||
                            pkg != aiPrefs.getString("ai_unlock_request_pkg", "") ||
                            aiPrefs.getString("app_mode_" + pkg, "unlimited") != "blocked") {
                            Toast.makeText(this, "Запрос устарел", Toast.LENGTH_LONG).show()
                            return@setPositiveButton
                        }
                        val ok = aiPrefs.edit()
                            .putLong("ai_unlock_until_" + pkg, System.currentTimeMillis() + 15 * 60000L)
                            .putString("ai_control_last", "Родитель одобрил 15 минут: $name")
                            .putLong("ai_control_last_at", System.currentTimeMillis())
                            .remove("ai_unlock_request_pkg").remove("ai_unlock_request_name")
                            .remove("ai_unlock_request_at").remove("pin_failures").remove("pin_retry_after").commit()
                        if (ok) {
                            appendAiAudit("Родитель одобрил 15 минут: $name")
                            reconcileManagedLimits()
                            Toast.makeText(this, "Разблокировка одобрена на 15 минут", Toast.LENGTH_LONG).show()
                        }
                        showAiChat()
                    }.show()
            }.show()
    }

    private fun showChildMode() {
        content.removeAllViews()
        addLabel(content,"Детский режим",28f,white,true)
        addLabel(content,if(LimitRules.schoolActive(aiPrefs)) "Школьный режим активен" else "Школьный режим не активен",15f,blue,true)
        addCard(content,"SOS — экстренный вызов","Открыть телефон для вызова 112","!") {
            try { startActivity(Intent(Intent.ACTION_DIAL,android.net.Uri.parse("tel:112"))) }
            catch(e: Exception) { Toast.makeText(this,"Откройте системный телефон или экран экстренного вызова",Toast.LENGTH_LONG).show() }
        }
        addLabel(content, "Настройки ограничений доступны родителю.", 14f, muted)
        val usage = ManagedLimitRunner.elapsedToday(this)
        addLabel(content,"Сегодня: "+(usage?.let { formatUsage(it) } ?: "Нет данных"),22f,blue,true)
        val limit = LimitRules.dailyMinutes(aiPrefs)
        addLabel(content, if (LimitRules.resting(aiPrefs)) "Сейчас время отдыха" else "Время отдыха сейчас не активно",14f,muted)
        if (usage != null && limit > 0) addLabel(content,"Осталось: "+formatUsage((limit*60000L-usage).coerceAtLeast(0L)),18f,blue,true)
        addLabel(content,if(limit>0) "Дневной лимит: "+formatUsage(limit*60000L) else "Дневной лимит не задан")
        if (usage != null && limit > 0 && usage >= limit*60000L) {
            addLabel(content,"Доступное время закончилось",24f,orange,true)
        }
        val pending = aiPrefs.getInt("extra_request",0).takeIf { aiPrefs.getString("extra_request_day","") == LimitRules.dateKey(Calendar.getInstance()) } ?: 0
        if (pending > 0) addLabel(content,"Ожидает подтверждения: $pending мин",15f,blue)
        val pendingApp = aiPrefs.getString("ai_unlock_request_name", "").orEmpty()
        if (pendingApp.isNotBlank()) addLabel(content, "Запрос на разблокировку: $pendingApp — ожидает родителя", 14f, blue)
        addCard(content,"Запросить дополнительное время","Требуется подтверждение родителя","◷") {
            val durations = intArrayOf(5,15,30,60)
            android.app.AlertDialog.Builder(this).setTitle("Дополнительное время")
                .setItems(arrayOf("5 минут","15 минут","30 минут","60 минут")) { _, index ->
                    aiPrefs.edit().putInt("extra_request",durations[index]).putString("extra_request_day",LimitRules.dateKey(Calendar.getInstance())).apply()
                    showChildMode()
                }.setNegativeButton("Отмена",null).show()
        }
        val extra = aiPrefs.getLong("extra_until",0L)-System.currentTimeMillis()
        if(extra>0) addLabel(content,"Дополнительное время: "+formatUsage(extra),18f,green,true)
        addCard(content,"Запросить разблокировку приложения","Только с одобрения родителя","🔓") { requestAiAppUnlock() }
        addCard(content,"Родительский режим","Вход по PIN","◇") { unlockParentMode() }
    }

    private fun requestExtraTime() {
        val choices = intArrayOf(5,15,30,60)
        android.app.AlertDialog.Builder(this).setTitle("Сколько времени нужно?")
            .setItems(choices.map { "$it мин" }.toTypedArray()) { _, index ->
                if (System.currentTimeMillis() < aiPrefs.getLong("pin_retry_after",0L)) {
                    Toast.makeText(this,"Повторите попытку позже",Toast.LENGTH_SHORT).show()
                    return@setItems
                }
                val pin = EditText(this).apply { hint = "PIN родителя"; inputType = 18 }
                android.app.AlertDialog.Builder(this).setTitle("Подтвердить дополнительные "+choices[index]+" мин")
                    .setView(pin).setNegativeButton("Отмена",null).setPositiveButton("Разрешить") { _,_ ->
                        val valid = runCatching {
                            val salt = android.util.Base64.decode(aiPrefs.getString("parent_salt",""),2)
                            java.security.MessageDigest.isEqual(pinHash(pin.text.toString(),salt).toByteArray(),aiPrefs.getString("parent_hash","").orEmpty().toByteArray())
                        }.getOrDefault(false)
                        if (valid) {
                            aiPrefs.edit().putLong("extra_until",System.currentTimeMillis()+choices[index]*60000L)
                                .remove("pin_failures").remove("pin_retry_after").apply()
                            reconcileManagedLimits()
                            showChildMode()
                        } else {
                            val failures = aiPrefs.getInt("pin_failures",0)+1
                            val edit = aiPrefs.edit().putInt("pin_failures",failures)
                            if(failures>=5) edit.putLong("pin_retry_after",System.currentTimeMillis()+60000L).putInt("pin_failures",0)
                            edit.apply()
                            Toast.makeText(this,"Неверный PIN",Toast.LENGTH_SHORT).show()
                        }
                    }.show()
            }.setNegativeButton("Отмена",null).show()
    }

    private fun unlockParentMode() {
        if (System.currentTimeMillis() < aiPrefs.getLong("pin_retry_after",0L)) {
            Toast.makeText(this,"Повторите попытку через минуту",Toast.LENGTH_SHORT).show()
            return
        }
        val pin = EditText(this).apply { hint = "PIN родителя"; inputType = 18 }
        android.app.AlertDialog.Builder(this).setTitle("Родительский режим").setView(pin)
            .setNegativeButton("Отмена",null).setPositiveButton("Войти") { _,_ ->
                val valid = runCatching {
                    val salt = android.util.Base64.decode(aiPrefs.getString("parent_salt",""),2)
                    val expected = aiPrefs.getString("parent_hash","").orEmpty()
                    java.security.MessageDigest.isEqual(pinHash(pin.text.toString(),salt).toByteArray(),expected.toByteArray())
                }.getOrDefault(false)
                if(valid) {
                    if (aiPrefs.getBoolean("parent_biometric",false)) {
                        android.app.AlertDialog.Builder(this)
                            .setTitle("Дополнительная проверка")
                            .setMessage("PIN подтверждён. Используйте биометрию или резервный вход по PIN, если датчик недоступен.")
                            .setPositiveButton("Биометрия") { _,_ -> authenticateParentBiometric { completeParentUnlock() } }
                            .setNeutralButton("Вход по PIN") { _,_ -> completeParentUnlock() }
                            .setNegativeButton("Отмена",null).show()
                    } else completeParentUnlock()
                } else {
                    val failures = aiPrefs.getInt("pin_failures",0)+1
                    val edit = aiPrefs.edit().putInt("pin_failures",failures)
                    if(failures>=5) edit.putLong("pin_retry_after",System.currentTimeMillis()+60000L).putInt("pin_failures",0)
                    edit.apply()
                    Toast.makeText(this,"Неверный PIN",Toast.LENGTH_SHORT).show()
                }
            }.show()
    }

    private fun showSettingsGroup(name: String) {
        content.removeAllViews()

        addCard(content, "← Назад", "Вернуться к настройкам", "↩") {
            showSettings()
        }

        addLabel(content, name, 25f, white, true)

        val subItems = when (name) {
            "Семья и участники", "Родительский аккаунт" -> listOf("Family ID")
            "Устройства" -> listOf("Family Connection Manager","Family Remote Management")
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
