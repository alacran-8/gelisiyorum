package com.gunlukgelisim.app.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gunlukgelisim.app.ui.theme.LocalIsDarkTheme
import java.time.DayOfWeek
import java.util.Locale

enum class RoutineType {
    NORMAL,
    WORK_LOG
}

@Entity(tableName = "routine_items")
data class RoutineItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val category: Category,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val daysMask: Int = ALL_DAYS_MASK,
    val note: String = "",
    val type: RoutineType = RoutineType.NORMAL,
    val customIcon: String? = null,
    val customColor: String? = null
) {
    fun isScheduledOn(dayOfWeek: DayOfWeek): Boolean {
        val bit = 1 shl (dayOfWeek.value - 1)
        return (daysMask and bit) != 0
    }

    fun formattedTime(): String = String.format(Locale.US, "%02d:%02d", hour, minute)

    fun timeInMinutes(): Int = hour * 60 + minute

    fun displayIcon(): ImageVector =
        if (category == Category.KENDI) {
            CustomTaskStyle.iconFor(customIcon)
        } else {
            category.icon
        }

    fun displayColor(isDark: Boolean): Color =
        if (category == Category.KENDI) {
            CustomTaskStyle.colorFor(customColor, isDark)
        } else {
            category.colorFor(isDark)
        }

    @Composable
    fun displayThemedColor(): Color = displayColor(LocalIsDarkTheme.current)

    companion object {
        const val ALL_DAYS_MASK = 127 // Pzt..Paz (7 bit)
        const val WEEKDAYS_MASK = 31  // Pzt..Cum
        const val WEEKEND_MASK = 96   // Cmt..Paz

        fun bitFor(dayOfWeek: DayOfWeek): Int = 1 shl (dayOfWeek.value - 1)
    }
}
