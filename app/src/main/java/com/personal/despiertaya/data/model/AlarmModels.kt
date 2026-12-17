package com.personal.despiertaya.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.DayOfWeek

enum class ChallengeType(val displayName: String, val shortDescription: String) {
    MATH("Matemáticas", "Resuelve operaciones aritméticas"),
    MEMORY("Secuencia de memoria", "Repite el patrón en cuadrícula 3×3"),
    SHAKE("Agitar teléfono", "30 sacudidas firmes"),
    BARCODE("Código de barras / QR", "Escanea el código guardado")
}

enum class MathDifficulty(val displayName: String, val example: String) {
    EASY("Fácil", "Sumas de una cifra (ej. 7 + 8)"),
    MEDIUM("Medio", "Sumas y restas de dos cifras sin negativos"),
    HARD("Difícil", "Multiplicaciones de dos cifras o combinadas")
}

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val isEnabled: Boolean = true,
    /** Bitmask for DayOfWeek: bit 0 = MONDAY .. bit 6 = SUNDAY. 0 = one-time alarm. */
    val daysOfWeekMask: Int = 0,
    val vibrate: Boolean = true,
    val challengeType: ChallengeType = ChallengeType.MATH,
    val mathDifficulty: MathDifficulty = MathDifficulty.EASY,
    val repetitions: Int = 1,
    val ringtoneUri: String? = null
) {
    fun isDaySelected(day: DayOfWeek): Boolean {
        val bit = 1 shl (day.value - 1)
        return (daysOfWeekMask and bit) != 0
    }

    fun toggleDay(day: DayOfWeek): AlarmEntity {
        val bit = 1 shl (day.value - 1)
        return copy(daysOfWeekMask = daysOfWeekMask xor bit)
    }

    fun formattedTime(): String = String.format("%02d:%02d", hour, minute)

    fun isRepeating(): Boolean = daysOfWeekMask != 0
}
