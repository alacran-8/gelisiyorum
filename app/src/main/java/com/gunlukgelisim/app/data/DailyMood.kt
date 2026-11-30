package com.gunlukgelisim.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_mood")
data class DailyMood(
    @PrimaryKey
    val date: String,
    val mood: Int,
    val energy: Int,
    val note: String? = null
) {
    companion object {
        fun moodLabel(mood: Int): String = when (mood) {
            1 -> "Çok kötü"
            2 -> "Kötü"
            3 -> "Normal"
            4 -> "İyi"
            5 -> "Harika"
            else -> "Normal"
        }

        fun energyLabel(energy: Int): String = when (energy) {
            1 -> "Çok düşük"
            2 -> "Düşük"
            3 -> "Orta"
            4 -> "Yüksek"
            5 -> "Çok yüksek"
            else -> "Orta"
        }
    }
}
