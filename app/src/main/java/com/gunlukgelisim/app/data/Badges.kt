package com.gunlukgelisim.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector

enum class BadgeType {
    STREAK,
    TOTAL_TASKS
}

enum class BadgeDefinition(
    val id: String,
    val type: BadgeType,
    val target: Int,
    val title: String,
    val celebrationText: String,
    val icon: ImageVector
) {
    STREAK_3(
        id = "streak_3",
        type = BadgeType.STREAK,
        target = 3,
        title = "3 günlük seri",
        celebrationText = "3 günlük seri rozeti kazandın",
        icon = Icons.Rounded.LocalFireDepartment
    ),
    STREAK_7(
        id = "streak_7",
        type = BadgeType.STREAK,
        target = 7,
        title = "7 günlük seri",
        celebrationText = "7 günlük seri rozeti kazandın",
        icon = Icons.Rounded.LocalFireDepartment
    ),
    STREAK_14(
        id = "streak_14",
        type = BadgeType.STREAK,
        target = 14,
        title = "14 günlük seri",
        celebrationText = "14 günlük seri rozeti kazandın",
        icon = Icons.Rounded.Whatshot
    ),
    STREAK_30(
        id = "streak_30",
        type = BadgeType.STREAK,
        target = 30,
        title = "30 günlük seri",
        celebrationText = "30 günlük seri rozeti kazandın",
        icon = Icons.Rounded.WorkspacePremium
    ),
    STREAK_60(
        id = "streak_60",
        type = BadgeType.STREAK,
        target = 60,
        title = "60 günlük seri",
        celebrationText = "60 günlük seri rozeti kazandın",
        icon = Icons.Rounded.MilitaryTech
    ),
    STREAK_100(
        id = "streak_100",
        type = BadgeType.STREAK,
        target = 100,
        title = "100 günlük seri",
        celebrationText = "100 günlük seri rozeti kazandın",
        icon = Icons.Rounded.EmojiEvents
    ),
    STREAK_365(
        id = "streak_365",
        type = BadgeType.STREAK,
        target = 365,
        title = "365 günlük seri",
        celebrationText = "365 günlük seri rozeti kazandın",
        icon = Icons.Rounded.EmojiEvents
    ),
    TASKS_50(
        id = "tasks_50",
        type = BadgeType.TOTAL_TASKS,
        target = 50,
        title = "50 görev",
        celebrationText = "50 görev tamamlama rozeti kazandın",
        icon = Icons.Rounded.Verified
    ),
    TASKS_250(
        id = "tasks_250",
        type = BadgeType.TOTAL_TASKS,
        target = 250,
        title = "250 görev",
        celebrationText = "250 görev tamamlama rozeti kazandın",
        icon = Icons.Rounded.WorkspacePremium
    ),
    TASKS_1000(
        id = "tasks_1000",
        type = BadgeType.TOTAL_TASKS,
        target = 1000,
        title = "1000 görev",
        celebrationText = "1000 görev tamamlama rozeti kazandın",
        icon = Icons.Rounded.EmojiEvents
    );

    companion object {
        fun fromId(id: String): BadgeDefinition? = entries.firstOrNull { it.id == id }
    }
}

data class BadgeProgressItem(
    val badge: BadgeDefinition,
    val earnedDateLabel: String?,
    val remainingLabel: String?
) {
    val isEarned: Boolean get() = earnedDateLabel != null
}

object BadgeEvaluator {

    fun findNewlyEarned(
        currentStreak: Int,
        longestStreak: Int,
        totalCompletedTasks: Int,
        alreadyEarned: Map<String, String>
    ): List<BadgeDefinition> {
        val effectiveStreak = maxOf(currentStreak, longestStreak)
        return BadgeDefinition.entries.filter { badge ->
            if (badge.id in alreadyEarned) return@filter false
            when (badge.type) {
                BadgeType.STREAK -> effectiveStreak >= badge.target
                BadgeType.TOTAL_TASKS -> totalCompletedTasks >= badge.target
            }
        }
    }

    fun buildProgressList(
        currentStreak: Int,
        totalCompletedTasks: Int,
        earnedBadges: Map<String, String>
    ): List<BadgeProgressItem> {
        return BadgeDefinition.entries.map { badge ->
            val earnedIso = earnedBadges[badge.id]
            if (earnedIso != null) {
                BadgeProgressItem(
                    badge = badge,
                    earnedDateLabel = formatEarnedDate(earnedIso),
                    remainingLabel = null
                )
            } else {
                val remainingLabel = when (badge.type) {
                    BadgeType.STREAK -> {
                        val rem = (badge.target - currentStreak).coerceAtLeast(1)
                        "$rem gün kaldı"
                    }
                    BadgeType.TOTAL_TASKS -> {
                        val rem = (badge.target - totalCompletedTasks).coerceAtLeast(1)
                        "$rem görev kaldı"
                    }
                }
                BadgeProgressItem(
                    badge = badge,
                    earnedDateLabel = null,
                    remainingLabel = remainingLabel
                )
            }
        }
    }

    fun formatEarnedDate(isoDate: String): String {
        val parsed = runCatching { DateUtils.parseStorageDate(isoDate) }.getOrNull()
            ?: return isoDate
        val monthShort = DateUtils.turkishMonthName(parsed.month).take(3)
        return "${parsed.dayOfMonth} $monthShort ${parsed.year}"
    }

    fun encodeEarnedBadges(map: Map<String, String>): String =
        map.entries.joinToString(";") { (id, date) -> "$id=$date" }

    fun decodeEarnedBadges(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(";")
            .mapNotNull { entry ->
                val parts = entry.split("=")
                if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                    parts[0] to parts[1]
                } else {
                    null
                }
            }
            .toMap()
    }

    fun encodeBadgeIdList(list: List<String>): String =
        list.filter { it.isNotBlank() }.distinct().joinToString(",")

    fun decodeBadgeIdList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }
}
