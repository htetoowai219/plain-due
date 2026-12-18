package com.plainsuite.plaindue.data.model

enum class DueCategory(
    val singularLabel: String,
    val pluralLabel: String,
) {
    SUBSCRIPTION("Subscription", "Subscriptions"),
    WARRANTY("Warranty", "Warranties"),
    EXPIRY("Expiry", "Expiry"),
    EVENT("Event", "Events"),
}

enum class CategoryFilter(
    val label: String,
    val category: DueCategory?,
) {
    ALL("All", null),
    SUBSCRIPTIONS("Subscriptions", DueCategory.SUBSCRIPTION),
    WARRANTIES("Warranties", DueCategory.WARRANTY),
    EXPIRY("Expiry", DueCategory.EXPIRY),
    EVENTS("Events", DueCategory.EVENT),
}

enum class RepeatFrequency(val label: String) {
    ONE_TIME("One-time"),
    MONTHLY("Monthly"),
    YEARLY("Yearly"),
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System"),
}

enum class ReminderLeadTime(
    val days: Int,
    val shortLabel: String,
) {
    ONE_DAY(1, "1d"),
    THREE_DAYS(3, "3d"),
    SEVEN_DAYS(7, "7d");

    companion object {
        fun fromDays(days: Int): ReminderLeadTime =
            entries.firstOrNull { it.days == days } ?: SEVEN_DAYS
    }
}
