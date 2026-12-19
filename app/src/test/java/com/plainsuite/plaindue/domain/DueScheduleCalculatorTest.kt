package com.plainsuite.plaindue.domain

import com.plainsuite.plaindue.data.local.DueItemEntity
import com.plainsuite.plaindue.data.model.DueCategory
import com.plainsuite.plaindue.data.model.RepeatFrequency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DueScheduleCalculatorTest {

    @Test
    fun `one-time item marks expired when target date is in the past`() {
        val today = LocalDate.of(2026, 12, 18)
        val item = entity(
            title = "Passport Renewal",
            category = DueCategory.EXPIRY,
            targetDate = LocalDate.of(2026, 11, 1),
            createdAt = LocalDate.of(2026, 10, 1),
            repeat = RepeatFrequency.ONE_TIME,
        )

        val display = DueScheduleCalculator.toDisplay(item, today)

        assertTrue(display.isExpired)
        assertFalse(display.isDueSoon)
        assertEquals("Expired", display.countdownLabel)
        assertEquals(0f, display.progressRatio, 0.0001f)
    }

    @Test
    fun `due soon item within 7 days sets warning flag and Today label at 0d`() {
        val today = LocalDate.of(2026, 12, 18)
        val dueInThreeDays = entity(
            title = "Cloudflare Domain",
            category = DueCategory.SUBSCRIPTION,
            targetDate = LocalDate.of(2026, 12, 21),
            createdAt = LocalDate.of(2026, 12, 1),
            repeat = RepeatFrequency.YEARLY,
            costCents = 1200L,
        )
        val dueToday = entity(
            title = "Gym",
            category = DueCategory.EVENT,
            targetDate = today,
            createdAt = today.minusDays(10),
            repeat = RepeatFrequency.ONE_TIME,
        )

        val threeDayDisplay = DueScheduleCalculator.toDisplay(dueInThreeDays, today)
        val todayDisplay = DueScheduleCalculator.toDisplay(dueToday, today)

        assertTrue(threeDayDisplay.isDueSoon)
        assertEquals("3d", threeDayDisplay.countdownLabel)
        assertTrue(todayDisplay.isDueSoon)
        assertEquals("Today", todayDisplay.countdownLabel)
        assertEquals(1f, todayDisplay.progressRatio, 0.0001f)
    }

    @Test
    fun `recurring monthly item rolls forward cleanly without expiring`() {
        val today = LocalDate.of(2026, 12, 18)
        val item = entity(
            title = "Music",
            category = DueCategory.SUBSCRIPTION,
            targetDate = LocalDate.of(2026, 10, 20),
            createdAt = LocalDate.of(2026, 9, 20),
            repeat = RepeatFrequency.MONTHLY,
            costCents = 1099L,
        )

        val display = DueScheduleCalculator.toDisplay(item, today)

        assertFalse(display.isExpired)
        assertEquals(LocalDate.of(2026, 12, 20), display.effectiveTargetDate)
        assertEquals(2L, display.daysRemaining)
        assertEquals("2d", display.countdownLabel)
        assertTrue(display.isDueSoon)
    }

    @Test
    fun `recurring monthly anchor on 31st preserves month-end without drift`() {
        val today = LocalDate.of(2026, 3, 15)
        val item = entity(
            title = "Server",
            category = DueCategory.SUBSCRIPTION,
            targetDate = LocalDate.of(2026, 1, 31),
            createdAt = LocalDate.of(2026, 1, 1),
            repeat = RepeatFrequency.MONTHLY,
            costCents = 2000L,
        )

        val display = DueScheduleCalculator.toDisplay(item, today)

        assertEquals(LocalDate.of(2026, 3, 31), display.effectiveTargetDate)
        assertEquals(LocalDate.of(2026, 2, 28), display.cycleStartDate)
    }

    @Test
    fun `summary normalizes monthly and yearly subscriptions grouped by currency`() {
        val today = LocalDate.of(2026, 12, 18)
        val items = listOf(
            entity(
                id = 1,
                title = "Monthly A",
                category = DueCategory.SUBSCRIPTION,
                targetDate = today.plusDays(3),
                createdAt = today.minusDays(10),
                repeat = RepeatFrequency.MONTHLY,
                costCents = 1650L,
                currencySymbol = "$",
            ),
            entity(
                id = 2,
                title = "Yearly B",
                category = DueCategory.SUBSCRIPTION,
                targetDate = today.plusDays(40),
                createdAt = today.minusDays(10),
                repeat = RepeatFrequency.YEARLY,
                costCents = 14400L, // $12/mo
                currencySymbol = "$",
            ),
            entity(
                id = 3,
                title = "Local Fiber",
                category = DueCategory.SUBSCRIPTION,
                targetDate = today.plusDays(12),
                createdAt = today.minusDays(10),
                repeat = RepeatFrequency.MONTHLY,
                costCents = 4500000L,
                currencySymbol = "MMK",
            ),
            entity(
                id = 4,
                title = "Expired Sub",
                category = DueCategory.SUBSCRIPTION,
                targetDate = today.minusDays(5),
                createdAt = today.minusDays(35),
                repeat = RepeatFrequency.ONE_TIME,
                costCents = 5000L,
                currencySymbol = "$",
            ),
            entity(
                id = 5,
                title = "Laptop Warranty",
                category = DueCategory.WARRANTY,
                targetDate = today.plusDays(5),
                createdAt = today.minusDays(30),
                repeat = RepeatFrequency.ONE_TIME,
                costCents = 99900L,
                currencySymbol = "$",
            ),
        ).map { DueScheduleCalculator.toDisplay(it, today) }

        val summary = DueScheduleCalculator.computeSummary(items)

        assertEquals(2, summary.subscriptionTotals.size)
        assertEquals("$", summary.subscriptionTotals[0].currencySymbol)
        assertEquals(2850L, summary.subscriptionTotals[0].monthlyCents)
        assertEquals(34200L, summary.subscriptionTotals[0].yearlyCents)
        assertEquals("MMK", summary.subscriptionTotals[1].currencySymbol)
        assertEquals(4500000L, summary.subscriptionTotals[1].monthlyCents)
        assertEquals(54000000L, summary.subscriptionTotals[1].yearlyCents)
        assertEquals(2, summary.dueThisWeekCount)
        assertEquals(4, summary.activeTrackersCount)
        assertEquals(1, summary.expiredItems.size)
        assertEquals("MMK 45000.00", DueScheduleCalculator.formatCurrency(4500000L, "MMK"))
        assertEquals("$28.50", DueScheduleCalculator.formatCurrency(2850L, "$"))
    }

    private fun entity(
        id: Long = 1L,
        title: String,
        category: DueCategory,
        targetDate: LocalDate,
        createdAt: LocalDate,
        repeat: RepeatFrequency,
        costCents: Long? = null,
        currencySymbol: String = "$",
    ) = DueItemEntity(
        id = id,
        title = title,
        category = category,
        targetDateEpochDay = targetDate.toEpochDay(),
        createdAtEpochDay = createdAt.toEpochDay(),
        repeatFrequency = repeat,
        costCents = costCents,
        currencySymbol = currencySymbol,
        reminderEnabled = false,
        reminderDaysBefore = 7,
        notes = "",
        isArchived = false,
    )
}
