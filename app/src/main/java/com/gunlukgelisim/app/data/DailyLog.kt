package com.gunlukgelisim.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "daily_logs",
    primaryKeys = ["date", "itemId"],
    foreignKeys = [
        ForeignKey(
            entity = RoutineItem::class,
            parentColumns = ["id"],
            childColumns = ["itemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["itemId"]),
        Index(value = ["date"])
    ]
)
data class DailyLog(
    val date: String,
    val itemId: Int,
    val completed: Boolean,
    val completedAt: Long? = null,
    val workHours: Float? = null
)
