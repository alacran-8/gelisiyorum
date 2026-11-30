package com.gunlukgelisim.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Entity(tableName = "future_notes")
data class FutureNote(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val text: String,
    val createdAt: Long,
    val deliverOn: String? = null,
    @ColumnInfo(defaultValue = "0")
    val delivered: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val favorite: Boolean = false
) {
    fun isPending(todayStr: String): Boolean =
        deliverOn != null && !delivered && deliverOn > todayStr

    fun isDue(todayStr: String): Boolean =
        deliverOn != null && !delivered && deliverOn <= todayStr

    fun isRotation(): Boolean = deliverOn == null

    fun createdLocalDate(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(createdAt).atZone(zoneId).toLocalDate()

    companion object {
        const val MAX_TEXT_LENGTH = 280
    }
}

object FutureNoteSelector {

    fun dueForToday(
        notes: List<FutureNote>,
        todayStr: String,
        sessionDeliveredIds: Set<Int> = emptySet()
    ): List<FutureNote> = notes
        .filter { note ->
            val target = note.deliverOn ?: return@filter false
            (!note.delivered && target <= todayStr) ||
                target == todayStr ||
                note.id in sessionDeliveredIds
        }
        .sortedWith(
            compareBy<FutureNote> { it.deliverOn.orEmpty() }
                .thenBy { it.createdAt }
                .thenBy { it.id }
        )

    fun dueForNotification(
        notes: List<FutureNote>,
        todayStr: String
    ): FutureNote? = notes
        .filter { it.isDue(todayStr) }
        .sortedWith(
            compareBy<FutureNote> { it.deliverOn.orEmpty() }
                .thenBy { it.createdAt }
                .thenBy { it.id }
        )
        .firstOrNull()

    fun rotationNotes(notes: List<FutureNote>): List<FutureNote> = notes
        .filter { it.isRotation() }
        .sortedWith(compareBy<FutureNote> { it.createdAt }.thenBy { it.id })

    fun rotationNoteForDate(
        notes: List<FutureNote>,
        date: LocalDate,
        offset: Int = 0
    ): FutureNote? {
        val pool = rotationNotes(notes)
        if (pool.isEmpty()) return null
        val size = pool.size.toLong()
        val index = Math.floorMod(date.toEpochDay() + offset.toLong(), size).toInt()
        return pool[index]
    }

    fun sortForMyNotes(
        notes: List<FutureNote>,
        todayStr: String
    ): List<FutureNote> {
        val visibleFavorites = mutableListOf<FutureNote>()
        val visibleOthers = mutableListOf<FutureNote>()
        val pending = mutableListOf<FutureNote>()

        notes.forEach { note ->
            when {
                note.isPending(todayStr) -> pending += note
                note.favorite -> visibleFavorites += note
                else -> visibleOthers += note
            }
        }

        val newestFirst = compareByDescending<FutureNote> { it.createdAt }.thenByDescending { it.id }
        val soonestFirst = compareBy<FutureNote> { it.deliverOn.orEmpty() }
            .thenByDescending { it.createdAt }
            .thenByDescending { it.id }

        return visibleFavorites.sortedWith(newestFirst) +
            visibleOthers.sortedWith(newestFirst) +
            pending.sortedWith(soonestFirst)
    }
}
