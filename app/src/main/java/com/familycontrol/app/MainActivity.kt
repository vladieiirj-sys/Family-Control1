
com.familycontrol.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
private val moduleGroups = listOf(
        "ОСНОВНАЯ ЗАЩИТА" to listOf(
            "Family System Guard",
            "Family Content Shield",
            "Family App Scanner",
            "Family App Lock",
            "Family Anti-Theft",
            "Family Device Health",
            "Family GeoSafe",
            "Family SOS Center",
            "Family Activity Monitor",
            "Family Risk Detector",
            "Family Permission Center",
            "Family Sleep Guard",
            "Family Anti-Scam",
            "Family Connect",
            "Family Network Guard",
            "Family School Mode",
            "Family Smart Rules",
            "Family Backup & Recovery"
        ),
        "КИБЕРБЕЗОПАСНОСТЬ" to listOf(
            "Family Threat Intelligence",
            "Family Behavior Analytics",
            "Family Privacy Guard",
            "Family Identity Guard",
            "Family Stranger Alert",
            "Family Cyberbullying Shield",
            "Family Digital Footprint",
            "Family Download Guard",
            "Family Firewall",
            "Family Malware Shield",
            "Family Sensor Guard",
            "Family Tamper Detection",
            "Family Bluetooth Guard",
            "Family Update Guard"
        ),
        "УПРАВЛЕНИЕ УСТРОЙСТВАМИ" to listOf(
            "Family Multi-Device",
            "Family Device Recovery",
            "Family Remote Management",
            "Family Admin Center",
            "Family Sync Engine",
            "Family Battery Guard",
            "Family Storage Guard"
        ),
        "ПОВСЕДНЕВНАЯ ЖИЗНЬ" to listOf(
            "Family Calendar",
            "Family Rewards",
            "Family Safe Journey",
            "Family Break Reminder",
            "Family Routine",
            "Family Focus Guard",
            "Family Dress Guard"
        ),
        "УВЕДОМЛЕНИЯ И ОТЧЁТЫ" to listOf(
            "Family Notification Center",
            "Family Audit Center",
            "Family AI Reports",
            "Family AI Recommendations"
        ),
        "FAMILY AI" to listOf(
            "Family AI Guardian",
            "Family AI Coach",
            "Family AI Strictness",
            "Family AI Authority",
            "Family AI Learning"
        ),
        "ЭКСТРЕННЫЕ ФУНКЦИИ" to listOf(
            "Family Emergency Mode",
            "Family Camera Guard"
        ),
        "FAMILY CLOUD" to listOf(
            "Family Cloud",
            "Family Family ID",
            "Family Connection Manager"
        ),
        "ЭКОНОМИКА И НАГРАДЫ" to listOf(
            "Family Coins",
            "Family Store",
            "Family Wallet",
            "Family Rewards Engine",
            "Family Purchase Approval",
            "Family Economy Control",
            "Family Auction"
        ),
        "ЦЕНТР УПРАВЛЕНИЯ" to listOf(
            "Family Command Center"
        )
    )
    private val bg = Color.rgb(13, 19, 38)
    private val card = Color.rgb(30, 42, 69)
    private val white = Color.WHITE
    private val muted = Color.rgb(175, 190, 218)
    private val blue = Color.rgb(116, 164, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        private fun showHome() {
        val layout = newPage()

        addText(layout, "🛡 FAMILY CONTROL", 26f, white, true)
        addText(
            layout,
            "COMMAND CENTER • VERSION 1.0",
            12f,
            blue,
            true
        )

        addCard(
            layout,
            "👦",
            "Добавить ребёнка",
            "Создать профиль и подключить детский телефон"
        ) {
            showAddChild()
        }

        addText(
            layout,
            "ВСЕ МОДУЛИ FAMILY CONTROL",
            17f,
            white,
            true
        )

        addText(
            layout,
            "Выбери категорию и открой нужный модуль.",
            13f,
            muted
        )

        for ((groupName, modules) in moduleGroups) {
            addText(layout, groupName, 13f, blue, true)

            for (moduleName in modules) {
                addCard(
                    layout,
                    "🛡",
                    moduleName,
                    "Открыть настройки и статус модуля"
                ) {
                    showPage(
                        moduleName,
                        "Модуль включён в архитектуру Family Control. Реальные функции, разрешения и синхронизация будут подключаться поэтапно."
                    )
                }
            }
        }

        addText(
            layout,
            "FAMILY CONTROL • CORE 1.0",
            11f,
            muted
        )

        setContentView(ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(layout)
        })
        }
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

    private fun newPage() =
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

    private fun addInput(
        layout: LinearLayout,
        hintText: String,
        type: Int
    ): EditText {
        val field = EditText(this).apply {
            hint = hintText
            setTextColor(white)
            setHintTextColor(muted)
            textSize = 16f
            inputType = type
            background = rounded(card, 14)
            setPadding(dp(15), dp(12), dp(15), dp(12))
            setSingleLine(true)
        }

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, dp(7), 0, dp(12))
        layout.addView(field, params)

        return field
    }

    private fun addButton(
        layout: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = makeText(label, 16f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = rounded(Color.rgb(64, 105, 190), 16)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, dp(12), 0, dp(10))
        layout.addView(button, params)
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

        addCard(
            layout,
            "📋",
            "Статус",
            "Этот раздел подготовлен. Подключение функций будет следующим этапом."
        ) {}

        addCard(
            layout,
            "🏠",
            "На главную",
            "Вернуться в Command Center"
        ) {
            showHome()
        }

        setContentView(ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(layout)
        })
    }

    private fun showAddChild() {
        val layout = newPage()

        addText(layout, "FAMILY CONTROL", 13f, blue, true)
        addText(layout, "Добавить ребёнка", 28f, white, true)
        addText(
            layout,
            "Создай профиль ребёнка для подключения его телефона к семейной системе.",
            15f,
            muted
        )

        addText(layout, "Имя ребёнка", 14f, white, true)

        val nameInput = addInput(
            layout,
            "Например, Алексей",
            InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_FLAG_CAP_WORDS
        )

        addText(layout, "Возраст", 14f, white, true)

        val ageInput = addInput(
            layout,
            "Укажи возраст",
            InputType.TYPE_CLASS_NUMBER
        )

        addText(
            layout,
            "СПОСОБ ПОДКЛЮЧЕНИЯ",
            13f,
            blue,
            true
        )

        addCard(
            layout,
            "🔳",
            "Подключить по QR-коду",
            "Подготовка приглашения для детского телефона"
        ) {
            Toast.makeText(
                this,
                "Сначала заполни данные ребёнка",
                Toast.LENGTH_SHORT
            ).show()
        }

        addCard(
            layout,
            "🔑",
            "Подключить по временному коду",
            "Подготовка одноразового приглашения"
        ) {
            Toast.makeText(
                this,
                "Сначала заполни данные ребёнка",
                Toast.LENGTH_SHORT
            ).show()
        }

        addButton(layout, "Продолжить") {
            val name = nameInput.text.toString().trim()
            val age = ageInput.text.toString().toIntOrNull()

            if (name.isEmpty()) {
                nameInput.error = "Введи имя ребёнка"
                return@addButton
            }

            if (age == null || age !in 1..18) {
                ageInput.error = "Укажи возраст от 1 до 18"
                return@addButton
            }

            showConnectionOptions(name, age)
        }

        addCard(
            layout,
            "🏠",
            "На главную",
            "Вернуться в Command Center"
        ) {
            showHome()
        }

        setContentView(ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(layout)
        })
    }

    private fun showConnectionOptions(name: String, age: Int) {
        val layout = newPage()

        addText(layout, "FAMILY CONTROL", 13f, blue, true)
        addText(layout, "Профиль ребёнка", 27f, white, true)
        addText(layout, "Имя: $name", 17f, white, true)
        addText(layout, "Возраст: $age", 15f, muted)

        addText(
            layout,
            "Выбери способ подключения детского устройства.",
            15f,
            muted
        )

        addCard(
            layout,
            "🔳",
            "QR-код",
            "Подключение с помощью камеры детского телефона"
        ) {
            showPage(
                "Подключение по QR",
                "Следующий этап — создание настоящего защищённого QR-приглашения через Family Cloud."
            )
        }

        addCard(
            layout,
            "🔑",
            "Временный код",
            "Подключение с помощью кода приглашения"
        ) {
            showPage(
                "Временный код",
                "Следующий этап — создание одноразового кода на сервере Family Cloud."
            )
        }

        addCard(
            layout,
            "⬅️",
            "Назад",
            "Вернуться к заполнению профиля"
        ) {
            showAddChild()
        }

        setContentView(ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(layout)
        })
    }

    private fun showHome() {
        val layout = newPage()

        addText(layout, "🛡 FAMILY CONTROL", 26f, white, true)
        addText(
            layout,
            "COMMAND CENTER  •  VERSION 1.0",
            12f,
            blue,
            true
        )

        val welcome = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(18))
            background = rounded(Color.rgb(43, 58, 96), 25)
        }

        welcome.addView(
            makeText("Семейный командный центр", 21f, white, true)
        )
        welcome.addView(
            makeText(
                "Единое управление безопасностью семьи",
                13f,
                muted
            )
        )

        val welcomeParams = LinearLayout.LayoutParams(-1, -2)
        welcomeParams.setMargins(0, dp(20), 0, dp(16))
        layout.addView(welcome, welcomeParams)

        addCard(
            layout,
            "👦",
            "Добавить ребёнка",
            "Создать профиль и подключить детский телефон"
        ) {
            showAddChild()
        }

        addText(layout, "СИСТЕМА ЗАЩИТЫ", 13f, blue, true)

        addCard(
            layout,
            "🤖",
            "Family AI Guardian",
            "Помощник и контроль выполнения правил"
        ) {
            showPage("Family AI Guardian", "Настройка полномочий AI.")
        }

        addCard(
            layout,
            "🛡",
            "Family System Guard",
            "Защита настроек устройства"
        ) {
            showPage("Family System Guard", "Настройки защиты устройства.")
        }

        addCard(
            layout,
            "🔞",
            "Family Content Shield",
            "Фильтрация нежелательного содержимого"
        ) {
            showPage("Family Content Shield", "Настройка семейных фильтров.")
        }

        addCard(
            layout,
            "🔒",
            "Family App Lock",
            "Правила доступа к приложениям"
        ) {
            showPage("Family App Lock", "Настройка ограничений.")
        }

        addCard(
            layout,
            "📍",
            "Family GeoSafe",
            "Геозоны и безопасность маршрутов"
        ) {
            showPage("Family GeoSafe", "Настройка геозон.")
        }

        addCard(
            layout,
            "🆘",
            "Family SOS Center",
            "Экстренная помощь"
        ) {
            showPage("Family SOS Center", "Экстренные контакты и помощь.")
        }

        addText(layout, "МОНИТОРИНГ И УПРАВЛЕНИЕ", 13f, blue, true)

        addCard(
            layout,
            "📊",
            "Family Activity Monitor",
            "Статистика активности устройств"
        ) {
            showPage("Family Activity Monitor", "История событий и статистика.")
        }

        addCard(
            layout,
            "🔔",
            "Family Notification Center",
            "Системные уведомления"
        ) {
            showPage("Family Notification Center", "Уведомления для родителя.")
        }

        addCard(
            layout,
            "📋",
            "Family Audit Center",
            "Журнал действий и решений AI"
        ) {
            showPage("Family Audit Center", "История действий системы.")
        }

        addCard(
            layout,
            "👕",
            "Family Dress Guard",
            "Правила одежды и видеоотчёты"
        ) {
            showPage(
                "Family Dress Guard",
                "Настройка прозрачных проверок по правилам родителя."
            )
        }

        addText(layout, "FAMILY CONTROL 1.0", 11f, muted)

        setContentView(ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(layout)
        })
    }
}
