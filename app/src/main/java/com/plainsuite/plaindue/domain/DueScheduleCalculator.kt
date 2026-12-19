package com.plainsuite.plaindue.domain

import com.plainsuite.plaindue.data.local.DueItemEntity
import com.plainsuite.plaindue.data.model.DueCategory
import com.plainsuite.plaindue.data.model.RepeatFrequency
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToLong

data class DueItemDisplay(
    val entity: DueItemEntity,
    val effectiveTargetDate: LocalDate,
    val cycleStartDate: LocalDate,
    val daysRemaining: Long,
    val isExpired: Boolean,
    val isDueSoon: Boolean,
    val progressRatio: Float,
    val countdownLabel: String,
    val metadataLine: String,
)

data class CurrencySubscriptionTotal(
    val currencySymbol: String,
    val monthlyCents: Long,
    val yearlyCents: Long,
)

data class SummaryMetrics(
    val subscriptionTotals: List<CurrencySubscriptionTotal>,
    val dueThisWeekCount: Int,
    val activeTrackersCount: Int,
    val expiredItems: List<DueItemDisplay>,
)

object DueScheduleCalculator {
    private val displayDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.US)

    fun toDisplay(
        entity: DueItemEntity,
        today: LocalDate = LocalDate.now(),
    ): DueItemDisplay {
        val anchorTarget = LocalDate.ofEpochDay(entity.targetDateEpochDay)
        val created = LocalDate.ofEpochDay(entity.createdAtEpochDay)

        val (effectiveTarget, cycleStart, isExpired) = when (entity.repeatFrequency) {
            RepeatFrequency.ONE_TIME -> {
                val expired = anchorTarget.isBefore(today)
                val safeStart = if (created.isAfter(anchorTarget)) anchorTarget else created
                Triple(anchorTarget, safeStart, expired)
            }

            RepeatFrequency.MONTHLY, RepeatFrequency.YEARLY -> {
                if (!anchorTarget.isBefore(today)) {
                    val previousCycle = stepBackward(anchorTarget, entity.repeatFrequency, 1)
                    val start = when {
                        !created.isAfter(previousCycle) -> previousCycle
                        created.isBefore(anchorTarget) -> created
                        else -> previousCycle
                    }
                    Triple(anchorTarget, start, false)
                } else {
                    val (rolledTarget, rolledStart) = rollForwardToCurrentCycle(
                        anchorTarget = anchorTarget,
                        frequency = entity.repeatFrequency,
                        today = today,
                    )
                    Triple(rolledTarget, rolledStart, false)
                }
            }
        }

        val daysRemaining = ChronoUnit.DAYS.between(today, effectiveTarget)
        val isDueSoon = !isExpired && daysRemaining in 0L..7L

        val progressRatio = if (isExpired) {
            0f
        } else {
            val totalSpan = ChronoUnit.DAYS.between(cycleStart, effectiveTarget).coerceAtLeast(1L)
            val elapsed = ChronoUnit.DAYS.between(cycleStart, today).coerceIn(0L, totalSpan)
            (elapsed.toFloat() / totalSpan.toFloat()).coerceIn(0f, 1f)
        }

        val countdownLabel = when {
            isExpired -> "Expired"
            daysRemaining == 0L -> "Today"
            else -> "${daysRemaining}d"
        }

        val metadataLine = buildMetadataLine(
            entity = entity,
            effectiveTarget = effectiveTarget,
        )

        return DueItemDisplay(
            entity = entity,
            effectiveTargetDate = effectiveTarget,
            cycleStartDate = cycleStart,
            daysRemaining = daysRemaining,
            isExpired = isExpired,
            isDueSoon = isDueSoon,
            progressRatio = progressRatio,
            countdownLabel = countdownLabel,
            metadataLine = metadataLine,
        )
    }

    fun sortForUpcomingList(items: List<DueItemDisplay>): List<DueItemDisplay> {
        return items.sortedWith(
            compareBy<DueItemDisplay> { it.isExpired }
                .thenBy { if (it.isExpired) -it.effectiveTargetDate.toEpochDay() else it.daysRemaining }
                .thenBy { it.entity.title.lowercase(Locale.US) }
                .thenBy { it.entity.id }
        )
    }

    fun computeSummary(items: List<DueItemDisplay>): SummaryMetrics {
        val active = items.filter { !it.isExpired }
        val expired = items
            .filter { it.isExpired }
            .sortedByDescending { it.effectiveTargetDate.toEpochDay() }

        val buckets = linkedMapOf<String, Pair<Double, Double>>()

        for (item in active) {
            val entity = item.entity
            if (entity.category != DueCategory.SUBSCRIPTION) continue
            val cost = entity.costCents ?: continue
            if (cost <= 0L) continue
            val currency = entity.currencySymbol.trim().ifEmpty { "$" }
            val (monthlyAcc, yearlyAcc) = buckets[currency] ?: (0.0 to 0.0)
            when (entity.repeatFrequency) {
                RepeatFrequency.MONTHLY -> buckets[currency] = (monthlyAcc + cost.toDouble()) to yearlyAcc
                RepeatFrequency.YEARLY -> buckets[currency] = monthlyAcc to (yearlyAcc + cost.toDouble())
                RepeatFrequency.ONE_TIME -> Unit
            }
        }

        val totals = buckets.map { (currency, pair) ->
            val (monthlyBase, yearlyBase) = pair
            CurrencySubscriptionTotal(
                currencySymbol = currency,
                monthlyCents = (monthlyBase + (yearlyBase / 12.0)).roundToLong(),
                yearlyCents = ((monthlyBase * 12.0) + yearlyBase).roundToLong(),
            )
        }

        return SummaryMetrics(
            subscriptionTotals = totals,
            dueThisWeekCount = active.count { it.isDueSoon },
            activeTrackersCount = active.size,
            expiredItems = expired,
        )
    }

    fun formatDate(date: LocalDate): String = displayDateFormatter.format(date)

    fun formatCurrency(cents: Long, symbol: String): String {
        val cleanSymbol = symbol.trim()
        val negative = cents < 0
        val absCents = kotlin.math.abs(cents)
        val whole = absCents / 100
        val fraction = absCents % 100
        val numberPart = String.format(Locale.US, "%d.%02d", whole, fraction)
        val sign = if (negative) "-" else ""
        return when {
            cleanSymbol.isEmpty() -> "$sign$numberPart"
            cleanSymbol.length == 1 && !cleanSymbol[0].isLetterOrDigit() -> "$sign$cleanSymbol$numberPart"
            else -> "$sign$cleanSymbol $numberPart"
        }
    }

    fun formatCompactCurrency(cents: Long, symbol: String): String {
        val cleanSymbol = symbol.trim()
        val whole = cents / 100
        val fraction = cents % 100
        val numberPart = if (fraction == 0L) {
            whole.toString()
        } else {
            String.format(Locale.US, "%d.%02d", whole, fraction)
        }
        return when {
            cleanSymbol.isEmpty() -> numberPart
            cleanSymbol.length == 1 && !cleanSymbol[0].isLetterOrDigit() -> "$cleanSymbol$numberPart"
            else -> "$cleanSymbol $numberPart"
        }
    }

    private fun buildMetadataLine(
        entity: DueItemEntity,
        effectiveTarget: LocalDate,
    ): String {
        val categoryName = entity.category.singularLabel
        val cost = entity.costCents
        val formattedDate = formatDate(effectiveTarget)

        return if (entity.category == DueCategory.SUBSCRIPTION && cost != null && cost > 0L) {
            val formattedCost = formatCompactCurrency(cost, entity.currencySymbol)
            when (entity.repeatFrequency) {
                RepeatFrequency.MONTHLY -> "$categoryName · $formattedCost/mo"
                RepeatFrequency.YEARLY -> "$categoryName · $formattedCost/yr"
                RepeatFrequency.ONE_TIME -> "$categoryName · $formattedCost"
            }
        } else if (cost != null && cost > 0L) {
            val formattedCost = formatCompactCurrency(cost, entity.currencySymbol)
            "$categoryName · $formattedCost · $formattedDate"
        } else {
            "$categoryName · $formattedDate"
        }
    }

    private fun rollForwardToCurrentCycle(
        anchorTarget: LocalDate,
        frequency: RepeatFrequency,
        today: LocalDate,
    ): Pair<LocalDate, LocalDate> {
        var step = when (frequency) {
            RepeatFrequency.MONTHLY -> ChronoUnit.MONTHS.between(anchorTarget, today).coerceAtLeast(0L)
            RepeatFrequency.YEARLY -> ChronoUnit.YEARS.between(anchorTarget, today).coerceAtLeast(0L)
            RepeatFrequency.ONE_TIME -> 0L
        }
        var candidate = stepForward(anchorTarget, frequency, step)
        while (candidate.isBefore(today)) {
            step += 1L
            candidate = stepForward(anchorTarget, frequency, step)
        }
        val previous = stepForward(anchorTarget, frequency, (step - 1L).coerceAtLeast(0L))
        return candidate to previous
    }

    private fun stepForward(
        date: LocalDate,
        frequency: RepeatFrequency,
        steps: Long,
    ): LocalDate = when (frequency) {
        RepeatFrequency.MONTHLY -> date.plusMonths(steps)
        RepeatFrequency.YEARLY -> date.plusYears(steps)
        RepeatFrequency.ONE_TIME -> date
    }

    private fun stepBackward(
        date: LocalDate,
        frequency: RepeatFrequency,
        steps: Long,
    ): LocalDate = when (frequency) {
        RepeatFrequency.MONTHLY -> date.minusMonths(steps)
        RepeatFrequency.YEARLY -> date.minusYears(steps)
        RepeatFrequency.ONE_TIME -> date
    }
}
