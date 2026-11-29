package com.example.model

import java.util.UUID

data class RadioAlarm(
    val id: String = UUID.randomUUID().toString(),
    val label: String = "Alarma de Radio",
    val hour: Int,
    val minute: Int,
    val daysOfWeek: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7), // 1=Mon, 7=Sun
    val stationId: String = RadioStation.RADIO_AUTENTICA_MEDELLIN.id,
    val stationName: String = RadioStation.RADIO_AUTENTICA_MEDELLIN.name,
    val streamUrl: String = RadioStation.RADIO_AUTENTICA_MEDELLIN.streamUrl,
    val isEnabled: Boolean = true,
    val autoOffMinutes: Int = 60, // Default 1 hour (60 min) or 2 hours (120 min)
    val wakeScreen: Boolean = true,
    val volume: Float = 0.9f
) {
    val formattedTime: String
        get() = String.format("%02d:%02d", hour, minute)

    val formattedPeriod: String
        get() = if (hour < 12) "AM" else "PM"

    val formattedTime12h: String
        get() {
            val h = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            return String.format("%02d:%02d", h, minute)
        }

    val daysSummary: String
        get() {
            if (daysOfWeek.size == 7) return "Todos los días"
            if (daysOfWeek == setOf(1, 2, 3, 4, 5)) return "Lunes a Viernes"
            if (daysOfWeek == setOf(6, 7)) return "Fines de semana"
            if (daysOfWeek.isEmpty()) return "Una sola vez"

            val dayNames = mapOf(
                1 to "Lun",
                2 to "Mar",
                3 to "Mié",
                4 to "Jue",
                5 to "Vie",
                6 to "Sáb",
                7 to "Dom"
            )
            return daysOfWeek.sorted().mapNotNull { dayNames[it] }.joinToString(", ")
        }

    val autoOffSummary: String
        get() = when (autoOffMinutes) {
            60 -> "Apagar en 1 hora"
            120 -> "Apagar en 2 horas"
            0 -> "Sin apagado automático"
            else -> "Apagar en $autoOffMinutes min"
        }
}
