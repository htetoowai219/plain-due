package com.plainsuite.plaindue.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.plainsuite.plaindue.data.local.DueItemEntity
import com.plainsuite.plaindue.data.model.DueCategory
import com.plainsuite.plaindue.data.model.ReminderLeadTime
import com.plainsuite.plaindue.data.model.RepeatFrequency
import com.plainsuite.plaindue.theme.PlainDueShapeTokens
import com.plainsuite.plaindue.theme.PlainDueSpacing
import com.plainsuite.plaindue.theme.PlainDueTheme
import com.plainsuite.plaindue.ui.icons.PlainDueIcons
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToLong

private val COMMON_CURRENCIES = listOf("$", "€", "£", "¥", "USD", "EUR", "GBP", "JPY", "MMK", "THB", "SGD")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditItemSheet(
    editingItem: DueItemEntity?,
    defaultReminderDays: Int,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long?,
        existingCreatedEpochDay: Long?,
        title: String,
        category: DueCategory,
        targetDateEpochDay: Long,
        repeatFrequency: RepeatFrequency,
        costCents: Long?,
        currencySymbol: String,
        reminderEnabled: Boolean,
        reminderDaysBefore: Int,
        notes: String,
    ) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography
    val context = LocalContext.current

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isoFormatter = remember { DateTimeFormatter.ISO_LOCAL_DATE }

    var title by remember(editingItem) { mutableStateOf(editingItem?.title.orEmpty()) }
    var category by remember(editingItem) {
        mutableStateOf(editingItem?.category ?: DueCategory.SUBSCRIPTION)
    }
    var targetDate by remember(editingItem) {
        mutableStateOf(
            editingItem?.let { LocalDate.ofEpochDay(it.targetDateEpochDay) }
                ?: LocalDate.now().plusDays(7)
        )
    }
    var currencySymbol by remember(editingItem) {
        mutableStateOf(editingItem?.currencySymbol?.ifBlank { "$" } ?: "$")
    }
    var costText by remember(editingItem) {
        mutableStateOf(
            editingItem?.costCents?.let { cents ->
                if (cents % 100L == 0L) {
                    (cents / 100L).toString()
                } else {
                    String.format(Locale.US, "%.2f", cents / 100.0)
                }
            }.orEmpty()
        )
    }
    var repeatFrequency by remember(editingItem) {
        mutableStateOf(editingItem?.repeatFrequency ?: RepeatFrequency.ONE_TIME)
    }
    var reminderEnabled by remember(editingItem) {
        mutableStateOf(editingItem?.reminderEnabled ?: false)
    }
    var reminderDaysBefore by remember(editingItem, defaultReminderDays) {
        mutableIntStateOf(editingItem?.reminderDaysBefore ?: defaultReminderDays)
    }
    var notes by remember(editingItem) { mutableStateOf(editingItem?.notes.orEmpty()) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ -> }

    fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val screenHeightDp = LocalConfiguration.current.screenHeightDp.dp
    val sheetShape = RoundedCornerShape(
        topStart = PlainDueSpacing.cardRadius,
        topEnd = PlainDueSpacing.cardRadius,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.statusBarsPadding(),
        shape = sheetShape,
        containerColor = colors.surface,
        contentColor = colors.onSurface,
        scrimColor = colors.background.copy(alpha = 0.90f),
        tonalElevation = 0.dp,
        dragHandle = null,
        sheetMaxWidth = 560.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = screenHeightDp * 0.92f)
                .border(
                    border = BorderStroke(PlainDueSpacing.borderWidth, colors.border),
                    shape = sheetShape,
                )
                .imePadding()
                .navigationBarsPadding(),
        ) {
            // Subtle drag handle bar (matching Plain Spend / Plain Notes)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = PlainDueSpacing.md, bottom = PlainDueSpacing.xs),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(32.dp)
                        .height(4.dp)
                        .clip(PlainDueShapeTokens.full)
                        .background(colors.border),
                )
            }

            // Fixed Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = PlainDueSpacing.lg,
                        end = PlainDueSpacing.sm,
                        top = PlainDueSpacing.xs,
                        bottom = PlainDueSpacing.sm,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (editingItem == null) "New Item" else "Edit Item",
                    style = typography.headlineMd,
                    color = colors.onSurface,
                )
                PlainIconButton(
                    icon = PlainDueIcons.Close,
                    contentDescription = "Close",
                    onClick = onDismiss,
                )
            }

            // Scrollable Form Body
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PlainDueSpacing.lg)
                    .padding(bottom = PlainDueSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.lg),
            ) {
                // Title
                Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs)) {
                    Text(
                        text = if (titleError) "Title (Required)" else "Title",
                        style = typography.labelMd,
                        color = if (titleError) colors.warning else colors.mutedText,
                    )
                    FlatInputField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (it.isNotBlank()) titleError = false
                        },
                        placeholder = "Item name",
                        textStyle = typography.bodyMd.copy(color = colors.onSurface),
                        isError = titleError,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                    )
                }

                // Category
                Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs)) {
                    Text(
                        text = "Category",
                        style = typography.labelMd,
                        color = colors.mutedText,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
                    ) {
                        DueCategory.entries.forEach { option ->
                            PlainFilterPill(
                                label = option.singularLabel,
                                selected = option == category,
                                onClick = { category = option },
                            )
                        }
                    }
                }

                // Target Date & Cost
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.md),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
                    ) {
                        Text(
                            text = "Target Date",
                            style = typography.labelMd,
                            color = colors.mutedText,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(PlainDueShapeTokens.md)
                                .background(colors.background)
                                .border(
                                    border = BorderStroke(PlainDueSpacing.borderWidth, colors.border),
                                    shape = PlainDueShapeTokens.md,
                                )
                                .clickable { showDatePicker = true }
                                .padding(
                                    horizontal = PlainDueSpacing.md,
                                    vertical = 10.dp,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = isoFormatter.format(targetDate),
                                style = typography.monoBase,
                                color = colors.onSurface,
                            )
                            Icon(
                                imageVector = PlainDueIcons.Calendar,
                                contentDescription = "Pick date",
                                tint = colors.mutedText,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
                    ) {
                        val isSubscription = category == DueCategory.SUBSCRIPTION
                        Text(
                            text = if (isSubscription) "Cost" else "Cost (Optional)",
                            style = typography.labelMd,
                            color = if (isSubscription) colors.onSurface else colors.mutedText,
                        )
                        FlatInputField(
                            value = costText,
                            onValueChange = { raw -> costText = sanitizeDecimalInput(raw) },
                            placeholder = "0.00",
                            leadingContent = {
                                Row(
                                    modifier = Modifier
                                        .padding(end = PlainDueSpacing.sm)
                                        .clip(PlainDueShapeTokens.sm)
                                        .background(colors.surface)
                                        .border(
                                            PlainDueSpacing.borderWidth,
                                            colors.border,
                                            PlainDueShapeTokens.sm,
                                        )
                                        .clickable { showCurrencyPicker = true }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = currencySymbol,
                                        style = typography.monoSm,
                                        color = colors.onSurface,
                                    )
                                    Icon(
                                        imageVector = PlainDueIcons.ChevronDown,
                                        contentDescription = "Choose currency",
                                        tint = colors.mutedText,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            },
                            textStyle = typography.monoBase.copy(color = colors.onSurface),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next,
                            ),
                        )
                    }
                }

                // Repeat
                Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs)) {
                    Text(
                        text = "Repeat",
                        style = typography.labelMd,
                        color = colors.mutedText,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
                    ) {
                        RepeatFrequency.entries.forEach { freq ->
                            PlainFilterPill(
                                label = freq.label,
                                selected = freq == repeatFrequency,
                                onClick = { repeatFrequency = freq },
                            )
                        }
                    }
                }

                // Remind Me Toggle + Lead Time
                Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(PlainDueShapeTokens.md)
                            .clickable {
                                val next = !reminderEnabled
                                reminderEnabled = next
                                if (next) requestNotificationPermissionIfNeeded()
                            }
                            .padding(vertical = PlainDueSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Remind Me",
                                style = typography.bodyMd,
                                color = colors.onSurface,
                            )
                            Text(
                                text = if (reminderEnabled) {
                                    "$reminderDaysBefore ${if (reminderDaysBefore == 1) "day" else "days"} before"
                                } else {
                                    "Off"
                                },
                                style = typography.monoSm,
                                color = colors.mutedText,
                            )
                        }

                        PlainSwitch(
                            checked = reminderEnabled,
                            onCheckedChange = { next ->
                                reminderEnabled = next
                                if (next) requestNotificationPermissionIfNeeded()
                            },
                        )
                    }

                    AnimatedVisibility(visible = reminderEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
                        ) {
                            ReminderLeadTime.entries.forEach { lead ->
                                PlainFilterPill(
                                    label = lead.shortLabel,
                                    selected = reminderDaysBefore == lead.days,
                                    isMonospace = true,
                                    onClick = { reminderDaysBefore = lead.days },
                                )
                            }
                        }
                    }
                }

                // Notes
                Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs)) {
                    Text(
                        text = "Notes",
                        style = typography.labelMd,
                        color = colors.mutedText,
                    )
                    FlatInputField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = "Serial number, receipt ref...",
                        textStyle = typography.bodySm.copy(color = colors.onSurface),
                        singleLine = false,
                        minLines = 3,
                        maxLines = 5,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                        ),
                    )
                }
            }

            // Pinned Bottom Footer
            PlainDivider()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .padding(horizontal = PlainDueSpacing.lg, vertical = PlainDueSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
            ) {
                PlainPrimaryButton(
                    text = "Save Item",
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp,
                    onClick = {
                        if (title.trim().isEmpty()) {
                            titleError = true
                        } else {
                            val parsedCents = parseDecimalToCents(costText)
                            onSave(
                                editingItem?.id,
                                editingItem?.createdAtEpochDay,
                                title,
                                category,
                                targetDate.toEpochDay(),
                                repeatFrequency,
                                parsedCents,
                                currencySymbol,
                                reminderEnabled,
                                reminderDaysBefore,
                                notes,
                            )
                        }
                    },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
                ) {
                    if (editingItem != null) {
                        PlainSecondaryButton(
                            text = "Delete",
                            borderColor = colors.warning,
                            contentColor = colors.warning,
                            modifier = Modifier.weight(1f),
                            onClick = { showDeleteConfirm = true },
                        )
                    }

                    PlainSecondaryButton(
                        text = "Cancel",
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss,
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(targetDate) {
            targetDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            tonalElevation = 0.dp,
            colors = DatePickerDefaults.colors(
                containerColor = colors.surface,
            ),
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            targetDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(
                        text = "Select",
                        style = typography.labelMd,
                        color = colors.primary,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(
                        text = "Cancel",
                        style = typography.labelMd,
                        color = colors.mutedText,
                    )
                }
            },
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = colors.surface,
                    titleContentColor = colors.mutedText,
                    headlineContentColor = colors.onSurface,
                    weekdayContentColor = colors.mutedText,
                    subheadContentColor = colors.mutedText,
                    navigationContentColor = colors.onSurface,
                    yearContentColor = colors.onSurface,
                    currentYearContentColor = colors.primary,
                    selectedYearContentColor = colors.onPrimary,
                    selectedYearContainerColor = colors.primary,
                    dayContentColor = colors.onSurface,
                    selectedDayContentColor = colors.onPrimary,
                    selectedDayContainerColor = colors.primary,
                    todayContentColor = colors.primary,
                    todayDateBorderColor = colors.primary,
                ),
            )
        }
    }

    if (showCurrencyPicker) {
        ItemCurrencyPickerDialog(
            currentCurrency = currencySymbol,
            onDismiss = { showCurrencyPicker = false },
            onSelect = { selected ->
                currencySymbol = selected
                showCurrencyPicker = false
            },
        )
    }

    if (showDeleteConfirm && editingItem != null) {
        FlatConfirmDialog(
            title = "Delete Item",
            message = "Remove \"${editingItem.title}\" from your trackers?",
            confirmLabel = "Delete",
            confirmColor = colors.warning,
            confirmTextColor = colors.onWarning,
            onConfirm = {
                showDeleteConfirm = false
                onDelete(editingItem.id)
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ItemCurrencyPickerDialog(
    currentCurrency: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography
    var customInput by rememberSaveable(currentCurrency) { mutableStateOf(currentCurrency) }

    PlainFlatDialog(onDismissRequest = onDismiss) {
        Text(
            text = "Currency",
            style = typography.titleMd,
            color = colors.onSurface,
        )
        Spacer(modifier = Modifier.height(PlainDueSpacing.md))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
        ) {
            COMMON_CURRENCIES.forEach { code ->
                PlainFilterPill(
                    label = code,
                    selected = customInput.trim().equals(code, ignoreCase = true),
                    isMonospace = true,
                    onClick = { customInput = code },
                )
            }
        }

        Spacer(modifier = Modifier.height(PlainDueSpacing.md))

        FlatInputField(
            value = customInput,
            onValueChange = { raw ->
                customInput = raw.filter { !it.isWhitespace() }.take(6)
            },
            placeholder = "Custom symbol or code (e.g. MMK, $)",
            textStyle = typography.monoMd.copy(color = colors.onSurface),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done,
            ),
        )

        Spacer(modifier = Modifier.height(PlainDueSpacing.lg))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm, Alignment.End),
        ) {
            PlainSecondaryButton(text = "Cancel", onClick = onDismiss)
            PlainPrimaryButton(
                text = "Apply",
                enabled = customInput.trim().isNotEmpty(),
                onClick = { onSelect(customInput.trim()) },
            )
        }
    }
}

@Composable
private fun FlatInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = 1,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val colors = PlainDueTheme.colors
    var isFocused by remember { mutableStateOf(false) }

    val borderColor = when {
        isError -> colors.warning
        isFocused -> colors.primary
        else -> colors.border
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = textStyle,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        cursorBrush = SolidColor(colors.primary),
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused },
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(PlainDueShapeTokens.md)
                    .background(colors.background)
                    .border(
                        border = BorderStroke(PlainDueSpacing.borderWidth, borderColor),
                        shape = PlainDueShapeTokens.md,
                    )
                    .padding(horizontal = PlainDueSpacing.md, vertical = 10.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            ) {
                if (leadingContent != null) {
                    leadingContent()
                }
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle.copy(color = colors.mutedText),
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}

private fun sanitizeDecimalInput(raw: String): String {
    val filtered = buildString {
        var seenDot = false
        var decimalsAfterDot = 0
        for (ch in raw) {
            when {
                ch.isDigit() -> {
                    if (!seenDot || decimalsAfterDot < 2) {
                        append(ch)
                        if (seenDot) decimalsAfterDot++
                    }
                }

                ch == '.' && !seenDot -> {
                    seenDot = true
                    if (isEmpty()) append('0')
                    append('.')
                }
            }
        }
    }
    return filtered
}

private fun parseDecimalToCents(raw: String): Long? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val parsed = trimmed.toDoubleOrNull() ?: return null
    return (parsed * 100.0).roundToLong().coerceAtLeast(0L)
}
