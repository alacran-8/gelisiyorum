package com.gunlukgelisim.app

import com.gunlukgelisim.app.data.BadgeDefinition
import com.gunlukgelisim.app.data.BadgeEvaluator
import com.gunlukgelisim.app.data.Category
import com.gunlukgelisim.app.data.CustomTaskStyle
import com.gunlukgelisim.app.data.DailyLog
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.FutureNote
import com.gunlukgelisim.app.data.FutureNoteSelector
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineScheduleGenerator
import com.gunlukgelisim.app.data.RoutineType
import com.gunlukgelisim.app.data.UserScheduleProfile
import com.gunlukgelisim.app.data.WeeklyReportCalculator
import com.gunlukgelisim.app.notify.AlarmScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class DomainLogicTest {

    @Test
    fun weeklyReport_excludesFutureTasksOnReportDay() {
        val sunday = LocalDate.of(2026, 4, 19)
        val routines = listOf(
            RoutineItem(id = 1, title = "Kahvaltı", category = Category.BESLENME, hour = 8, minute = 0),
            RoutineItem(id = 2, title = "Spor", category = Category.SPOR, hour = 18, minute = 0),
            RoutineItem(id = 3, title = "Kişisel gelişim", category = Category.GELISIM, hour = 21, minute = 0),
            RoutineItem(id = 4, title = "Kişisel bakım", category = Category.BAKIM, hour = 22, minute = 30)
        )
        // Önceki 6 günde tüm 4 görev tamamlandı, Pazar 20:00 itibarıyla da ilk 2 görev tamamlandı
        val logs = mutableListOf<DailyLog>()
        for (offset in 6L downTo 1L) {
            val d = sunday.minusDays(offset).toString()
            routines.forEach { logs += DailyLog(date = d, itemId = it.id, completed = true) }
        }
        logs += DailyLog(date = sunday.toString(), itemId = 1, completed = true)
        logs += DailyLog(date = sunday.toString(), itemId = 2, completed = true)

        val summary = WeeklyReportCalculator.calculate(
            routines = routines,
            logs = logs,
            moods = emptyList(),
            endDate = sunday,
            cutoffTime = LocalTime.of(20, 0)
        )

        assertEquals(100, summary.completionPct)
        assertTrue(summary.hasScheduledTasks)
        assertEquals(100, summary.bestCategory?.percentage)
    }

    @Test
    fun scheduleGenerator_defaultWorkingProfile_matchesFormulaAndRoundsTo5Min() {
        val profile = UserScheduleProfile(
            wakeTime = "07:30",
            sleepTime = "23:30",
            works = true,
            workStart = "09:00",
            workEnd = "18:00"
        )
        val generated = RoutineScheduleGenerator.buildRoutines(profile)
        assertEquals(10, generated.size)
        val byTitle = generated.associateBy { it.title }

        assertEquals("08:00", byTitle["Kahvaltı"]?.formattedTime())
        assertEquals("09:00", byTitle["İş başlangıcı"]?.formattedTime())
        assertEquals("10:30", byTitle["Rutin hareket (esneme / kısa yürüyüş)"]?.formattedTime())
        assertEquals("13:30", byTitle["Öğle yemeği"]?.formattedTime())
        assertEquals("16:00", byTitle["Özel aktivite"]?.formattedTime())
        assertEquals("18:30", byTitle["Spor"]?.formattedTime())
        assertEquals("19:30", byTitle["Akşam yemeği"]?.formattedTime())
        assertEquals("20:30", byTitle["Bugün kaç saat çalıştın?"]?.formattedTime())
        assertEquals("21:00", byTitle["Kişisel gelişim (okuma / öğrenme)"]?.formattedTime())
        assertEquals("22:30", byTitle["Kişisel bakım"]?.formattedTime())
        assertTrue(generated.all { it.enabled })
    }

    @Test
    fun scheduleGenerator_notWorking_disablesWorkTasksAndUsesDefaults() {
        val profile = UserScheduleProfile(
            wakeTime = "08:02",
            sleepTime = "23:58",
            works = false
        )
        val generated = RoutineScheduleGenerator.buildRoutines(profile)
        assertEquals(10, generated.size)
        val byTitle = generated.associateBy { it.title }

        assertEquals("08:30", byTitle["Kahvaltı"]?.formattedTime())
        assertEquals("13:00", byTitle["Öğle yemeği"]?.formattedTime())
        assertEquals("16:00", byTitle["Özel aktivite"]?.formattedTime())
        assertEquals("18:00", byTitle["Spor"]?.formattedTime())
        assertFalse(byTitle["İş başlangıcı"]!!.enabled)
        assertFalse(byTitle["Bugün kaç saat çalıştın?"]!!.enabled)
        assertTrue(generated.all { it.minute % 5 == 0 })
    }

    @Test
    fun badgeEvaluator_awardsMilestonesAndCalculatesRemaining() {
        val newlyEarned = BadgeEvaluator.findNewlyEarned(
            currentStreak = 7,
            longestStreak = 7,
            totalCompletedTasks = 55,
            alreadyEarned = mapOf(BadgeDefinition.STREAK_3.id to "2026-04-06")
        )
        assertEquals(
            listOf(BadgeDefinition.STREAK_7, BadgeDefinition.TASKS_50),
            newlyEarned
        )

        val progress = BadgeEvaluator.buildProgressList(
            currentStreak = 7,
            totalCompletedTasks = 55,
            earnedBadges = mapOf(
                BadgeDefinition.STREAK_3.id to "2026-04-06",
                BadgeDefinition.STREAK_7.id to "2026-04-10",
                BadgeDefinition.TASKS_50.id to "2026-04-10"
            )
        )
        val streak14 = progress.first { it.badge == BadgeDefinition.STREAK_14 }
        assertFalse(streak14.isEarned)
        assertEquals("7 gün kaldı", streak14.remainingLabel)

        val tasks250 = progress.first { it.badge == BadgeDefinition.TASKS_250 }
        assertFalse(tasks250.isEarned)
        assertEquals("195 görev kaldı", tasks250.remainingLabel)
    }

    @Test
    fun findMatchingExisting_preservesWorkLogIdWhenTitleRenamed() {
        val existing = listOf(
            RoutineItem(
                id = 42,
                title = "Çalışma saatim",
                category = Category.IS,
                hour = 20,
                minute = 0,
                type = RoutineType.WORK_LOG
            )
        )
        val generated = RoutineScheduleGenerator.buildRoutines(UserScheduleProfile())
            .first { it.type == RoutineType.WORK_LOG }

        val match = RoutineScheduleGenerator.findMatchingExisting(generated, existing, emptySet())
        assertEquals(42, match?.id)
    }

    @Test
    fun findMatchingExisting_skipsKendiCategoryForWorkLogAndTitle() {
        val customWorkLog = RoutineItem(
            id = 10,
            title = "Bugün kaç saat çalıştın?",
            category = Category.KENDI,
            hour = 21,
            minute = 0,
            type = RoutineType.WORK_LOG
        )
        val customBreakfast = RoutineItem(
            id = 11,
            title = "Kahvaltı",
            category = Category.KENDI,
            hour = 9,
            minute = 0
        )
        val generated = RoutineScheduleGenerator.buildRoutines(UserScheduleProfile())
        val workLogTarget = generated.first { it.type == RoutineType.WORK_LOG }
        val breakfastTarget = generated.first { it.title == "Kahvaltı" }

        assertEquals(
            null,
            RoutineScheduleGenerator.findMatchingExisting(
                workLogTarget,
                listOf(customWorkLog),
                emptySet()
            )
        )
        assertEquals(
            null,
            RoutineScheduleGenerator.findMatchingExisting(
                breakfastTarget,
                listOf(customBreakfast),
                emptySet()
            )
        )
    }

    @Test
    fun futureNotes_dueSelectionAndDeterministicRotationWork() {
        val today = LocalDate.of(2026, 4, 15)
        val todayStr = "2026-04-15"
        val notes = listOf(
            FutureNote(id = 1, text = "Döngü 1", createdAt = 1_000L, deliverOn = null),
            FutureNote(id = 2, text = "Döngü 2", createdAt = 2_000L, deliverOn = null, favorite = true),
            FutureNote(id = 3, text = "Döngü 3", createdAt = 3_000L, deliverOn = null),
            FutureNote(id = 4, text = "Gecikmiş not", createdAt = 4_000L, deliverOn = "2026-04-10", delivered = false),
            FutureNote(id = 5, text = "Bugün açılacak", createdAt = 5_000L, deliverOn = "2026-04-15", delivered = false),
            FutureNote(id = 6, text = "Gelecek not", createdAt = 6_000L, deliverOn = "2026-06-01", delivered = false),
            FutureNote(id = 7, text = "Eski açılmış", createdAt = 7_000L, deliverOn = "2026-03-01", delivered = true)
        )

        val dueToday = FutureNoteSelector.dueForToday(notes, todayStr)
        assertEquals(listOf(4, 5), dueToday.map { it.id })
        assertEquals(4, FutureNoteSelector.dueForNotification(notes, todayStr)?.id)

        // Oturum içinde teslim edildi işaretlense bile görünür kalır
        val afterMarked = notes.map { if (it.id == 4) it.copy(delivered = true) else it }
        val dueWithSession = FutureNoteSelector.dueForToday(afterMarked, todayStr, sessionDeliveredIds = setOf(4))
        assertEquals(listOf(4, 5), dueWithSession.map { it.id })

        // Aynı gün hep aynı döngü notu, ardışık 3 günde tekrar etmeden hepsi döner
        assertEquals(
            FutureNoteSelector.rotationNoteForDate(notes, today),
            FutureNoteSelector.rotationNoteForDate(notes, today)
        )
        val seenIds = (0L until 3L).map { offset ->
            FutureNoteSelector.rotationNoteForDate(notes, today.plusDays(offset))!!.id
        }.toSet()
        assertEquals(setOf(1, 2, 3), seenIds)

        // Notlarım sıralaması: favoriler üstte, bekleyenler sonda
        val sorted = FutureNoteSelector.sortForMyNotes(notes, todayStr)
        assertEquals(2, sorted.first().id)
        assertEquals(6, sorted.last().id)
        assertTrue(notes.first { it.id == 6 }.isPending(todayStr))
        assertFalse(notes.first { it.id == 5 }.isPending(todayStr))

        // Türkçe tarih lokatif eki
        assertEquals("15 Nisan 2026'da", DateUtils.formatTurkishDateWithLocative(LocalDate.of(2026, 4, 15)))
        assertEquals("15 Nisan 2027'de", DateUtils.formatTurkishDateWithLocative(LocalDate.of(2027, 4, 15)))
        assertEquals("15 Nisan 2025'te", DateUtils.formatTurkishDateWithLocative(LocalDate.of(2025, 4, 15)))
    }

    @Test
    fun morningNoteTime_addsTenMinutesToWakeTimeOrUsesDefault() {
        assertEquals(7 to 40, AlarmScheduler.computeMorningNoteTime(null))
        assertEquals(7 to 40, AlarmScheduler.computeMorningNoteTime(""))
        assertEquals(7 to 40, AlarmScheduler.computeMorningNoteTime("07:30"))
        assertEquals(6 to 55, AlarmScheduler.computeMorningNoteTime("06:45"))
        assertEquals(0 to 5, AlarmScheduler.computeMorningNoteTime("23:55"))
    }

    @Test
    fun customTaskStyle_resolvesCustomIconAndColorForKendiOnly() {
        assertEquals(24, CustomTaskStyle.icons.size)
        assertEquals(8, CustomTaskStyle.colors.size)

        val customTask = RoutineItem(
            id = 1,
            title = "Su iç",
            category = Category.KENDI,
            hour = 10,
            minute = 0,
            customIcon = "water",
            customColor = "blue"
        )
        assertEquals(CustomTaskStyle.iconFor("water"), customTask.displayIcon())
        assertEquals(CustomTaskStyle.colorFor("blue", isDark = false), customTask.displayColor(isDark = false))
        assertEquals(CustomTaskStyle.colorFor("blue", isDark = true), customTask.displayColor(isDark = true))

        val standardTask = RoutineItem(
            id = 2,
            title = "Kahvaltı",
            category = Category.BESLENME,
            hour = 8,
            minute = 0,
            customIcon = "water",
            customColor = "blue"
        )
        assertEquals(Category.BESLENME.icon, standardTask.displayIcon())
        assertEquals(Category.BESLENME.colorFor(false), standardTask.displayColor(isDark = false))
    }
}
