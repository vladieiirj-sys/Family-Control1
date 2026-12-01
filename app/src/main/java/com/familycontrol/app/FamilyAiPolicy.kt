package com.familycontrol.app

import android.content.SharedPreferences
import java.util.Calendar

/**
 * Local enforcement boundary. Never execute arbitrary AI-generated instructions.
 * AI may only tighten an existing daily limit or enable school scheduling.
 * Zero minutes of autonomous extension; all other changes remain parent-controlled.
 */
internal object FamilyAiPolicy {
    const val MAX_AUTONOMOUS_EXTENSION_MINUTES = 0

    sealed class Command {
        data class TightenDailyLimit(val minutes: Int) : Command()
        object EnableSchoolSchedule : Command()
    }

    fun parse(text: String): Command? {
        val normalized = text.lowercase(java.util.Locale.ROOT).trim()
        val limit = Regex("""^(?:уменьши|сократи|снизь|ужесточи)\s+(?:мне\s+)?(?:дневной\s+)?лимит\s+(?:до\s+)?(\d{1,4})(?:\s*(?:минут|мин|минута|минуты))?[.!?]?$""").matchEntire(normalized)
        if (limit != null) return limit.groupValues[1].toIntOrNull()?.let { Command.TightenDailyLimit(it) }
        if (normalized in setOf("включи школьный режим", "включи школьное расписание")) return Command.EnableSchoolSchedule
        return null
    }

    internal fun mayTighten(current: Int, requested: Int): Boolean =\n        current > 0 && requested >= 15 && requested < current\n\n    fun execute(prefs: SharedPreferences, command: Command): String {
        if (!prefs.getBoolean("ai_autonomous_controls_enabled", false)) return "Автоуправление Family AI выключено родителем."
        if (prefs.getBoolean("child_mode", false)) return "Изменять настройки через AI можно только в родительском режиме."
        val result = when (command) {
            is Command.TightenDailyLimit -> {
                val current = LimitRules.dailyMinutes(prefs)
                val requested = command.minutes
                when {
                    !LimitRules.dailyEnabled(prefs) || current <= 0 ->
                        "Лимит не установлен. Family AI не может назначить новый лимит без родителя."
                    !mayTighten(current, requested) ->
                        "Изменение отклонено: AI может только уменьшать действующий лимит, минимум до 15 минут."
                    else -> {
                        val day = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
                        // Extra time is parent-granted; AI cannot revoke or modify it.
                        val extra = if (prefs.getString("extra_day", "") == LimitRules.dateKey(Calendar.getInstance()))
                            prefs.getInt("extra_minutes", 0).coerceAtLeast(0) else 0
                        val newBase = requested - extra
                        if (newBase < 15) "Изменение отклонено: уже выданное родителем дополнительное время не изменяется."
                        else {
                            val saved = prefs.edit().putInt("day_$day", newBase)
                                .putString("ai_control_last", "Уменьшен дневной лимит: $current → $requested мин")
                                .putLong("ai_control_last_at", System.currentTimeMillis()).commit()
                            if (saved) "Дневной лимит уменьшен до $requested минут." else "Не удалось сохранить изменение лимита."
                        }
                    }
                }
            }
            Command.EnableSchoolSchedule -> {
                if (prefs.getBoolean("school_enabled", false)) "Школьное расписание уже включено."
                else {
                    val saved = prefs.edit().putBoolean("school_enabled", true)
                        .putString("ai_control_last", "Включено школьное расписание")
                        .putLong("ai_control_last_at", System.currentTimeMillis()).commit()
                    if (saved) "Школьное расписание включено." else "Не удалось сохранить школьное расписание."
                }
            }
        }
        return result
    }
}
