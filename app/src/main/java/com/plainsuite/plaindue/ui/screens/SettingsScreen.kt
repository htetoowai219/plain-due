package com.plainsuite.plaindue.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.plainsuite.plaindue.BuildConfig
import com.plainsuite.plaindue.R
import com.plainsuite.plaindue.data.backup.ImportMode
import com.plainsuite.plaindue.data.model.ReminderLeadTime
import com.plainsuite.plaindue.data.model.ThemeMode
import com.plainsuite.plaindue.data.preferences.UserPreferences
import com.plainsuite.plaindue.theme.PlainDueShapeTokens
import com.plainsuite.plaindue.theme.PlainDueSpacing
import com.plainsuite.plaindue.theme.PlainDueTheme
import com.plainsuite.plaindue.ui.PendingImport
import com.plainsuite.plaindue.ui.components.ImportBackupDialog
import com.plainsuite.plaindue.ui.components.PlainCard
import com.plainsuite.plaindue.ui.components.PlainFilterPill
import com.plainsuite.plaindue.ui.components.PlainFlatDialog
import com.plainsuite.plaindue.ui.components.PlainIconButton
import com.plainsuite.plaindue.ui.components.PlainPrimaryButton
import com.plainsuite.plaindue.ui.components.PlainSecondaryButton
import com.plainsuite.plaindue.ui.components.PlainTopBar
import com.plainsuite.plaindue.ui.icons.PlainDueIcons
import kotlinx.coroutines.delay
import java.time.LocalDate

private val CURRENCY_OPTIONS = listOf("$", "€", "£", "¥")

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    pendingImport: PendingImport?,
    statusMessage: String?,
    onBack: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectReminderDays: (Int) -> Unit,
    onSelectCurrency: (String) -> Unit,
    onExportUriSelected: (android.net.Uri) -> Unit,
    onImportUriSelected: (android.net.Uri) -> Unit,
    onConfirmImport: (ImportMode) -> Unit,
    onCancelImport: () -> Unit,
    onDismissStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography
    var showCurrencyPicker by rememberSaveable { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) onExportUriSelected(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onImportUriSelected(uri)
    }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(2_600)
            onDismissStatus()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
        ) {
            PlainTopBar(
                title = "Settings",
                navigationIcon = {
                    PlainIconButton(
                        icon = PlainDueIcons.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                    )
                },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PlainDueSpacing.lg, vertical = PlainDueSpacing.sm)
                    .padding(bottom = PlainDueSpacing.xxl),
                verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.md),
            ) {
                // App Identity Card (matching Plain Notes & Plain Spend)
                PlainCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.lg),
                    ) {
                        Image(
                            painter = painterResource(
                                id = if (colors.isDark) {
                                    R.drawable.ic_app_icon_dark
                                } else {
                                    R.drawable.ic_app_icon_light
                                },
                            ),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier.size(48.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = typography.titleMd,
                                color = colors.onSurface,
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} · ${stringResource(R.string.suite_name)}",
                                style = typography.monoSm,
                                color = colors.mutedText,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(PlainDueSpacing.xs))

                // Theme Card (matching Plain Notes full-width segmented pill track)
                PlainCard(
                    contentPadding = PaddingValues(PlainDueSpacing.lg),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.md)) {
                        Text(
                            text = "Theme",
                            style = typography.titleMd,
                            color = colors.onSurface,
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(PlainDueShapeTokens.full)
                                .background(colors.background)
                                .border(
                                    PlainDueSpacing.borderWidth,
                                    colors.border,
                                    PlainDueShapeTokens.full,
                                )
                                .padding(PlainDueSpacing.xs),
                            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                SegmentedPolarityPill(
                                    label = mode.label,
                                    selected = preferences.themeMode == mode,
                                    onClick = { onSelectTheme(mode) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                // Default Reminder Row Card
                PlainCard(
                    contentPadding = PaddingValues(
                        horizontal = PlainDueSpacing.lg,
                        vertical = PlainDueSpacing.md,
                    ),
                ) {
                    ResponsiveRow(
                        label = "Default Reminder",
                        controls = {
                            Row(horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs)) {
                                ReminderLeadTime.entries.forEach { lead ->
                                    PlainFilterPill(
                                        label = lead.shortLabel,
                                        selected = preferences.defaultReminderDays == lead.days,
                                        isMonospace = true,
                                        onClick = { onSelectReminderDays(lead.days) },
                                    )
                                }
                            }
                        },
                    )
                }

                // Currency Unit Selector Card (matching Plain Spend)
                PlainCard(
                    contentPadding = PaddingValues(
                        horizontal = PlainDueSpacing.lg,
                        vertical = PlainDueSpacing.md,
                    ),
                    onClick = { showCurrencyPicker = true },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Currency Unit",
                            style = typography.bodyMd,
                            color = colors.onSurface,
                        )
                        Row(
                            modifier = Modifier
                                .height(32.dp)
                                .clip(PlainDueShapeTokens.full)
                                .background(colors.background)
                                .border(
                                    PlainDueSpacing.borderWidth,
                                    colors.border,
                                    PlainDueShapeTokens.full,
                                )
                                .padding(horizontal = PlainDueSpacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
                        ) {
                            Text(
                                text = preferences.currencySymbol,
                                style = typography.monoSm,
                                color = colors.onSurface,
                            )
                            Icon(
                                imageVector = PlainDueIcons.ChevronDown,
                                contentDescription = "Select currency unit",
                                tint = colors.mutedText,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }

                // Export Data (.json) Card
                PlainCard(
                    contentPadding = PaddingValues(PlainDueSpacing.lg),
                    onClick = {
                        val fileName = "plain-due-backup-${LocalDate.now()}.json"
                        exportLauncher.launch(fileName)
                    },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Export Data (.json)",
                            style = typography.bodyMd,
                            color = colors.onSurface,
                        )
                        Icon(
                            imageVector = PlainDueIcons.Export,
                            contentDescription = "Export data",
                            tint = colors.mutedText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Import Backup (.json) Card
                PlainCard(
                    contentPadding = PaddingValues(PlainDueSpacing.lg),
                    onClick = {
                        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Import Backup (.json)",
                            style = typography.bodyMd,
                            color = colors.onSurface,
                        )
                        Icon(
                            imageVector = PlainDueIcons.Import,
                            contentDescription = "Import backup",
                            tint = colors.mutedText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = statusMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 640.dp)
                .padding(horizontal = PlainDueSpacing.lg, vertical = PlainDueSpacing.lg),
        ) {
            PlainCard(
                borderColor = colors.primary,
                contentPadding = PaddingValues(
                    horizontal = PlainDueSpacing.lg,
                    vertical = PlainDueSpacing.md,
                ),
                onClick = onDismissStatus,
            ) {
                Text(
                    text = statusMessage.orEmpty(),
                    style = typography.monoSm,
                    color = colors.primary,
                )
            }
        }
    }

    if (showCurrencyPicker) {
        CurrencyPickerDialog(
            currentCurrency = preferences.currencySymbol,
            onDismiss = { showCurrencyPicker = false },
            onSelect = { symbol ->
                onSelectCurrency(symbol)
                showCurrencyPicker = false
            },
        )
    }

    if (pendingImport != null) {
        ImportBackupDialog(
            itemCount = pendingImport.itemCount,
            onConfirm = onConfirmImport,
            onDismiss = onCancelImport,
        )
    }
}

@Composable
private fun SegmentedPolarityPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography

    Box(
        modifier = modifier
            .clip(PlainDueShapeTokens.full)
            .background(if (selected) colors.surface else Color.Transparent)
            .then(
                if (selected) {
                    Modifier.border(
                        PlainDueSpacing.borderWidth,
                        colors.primary,
                        PlainDueShapeTokens.full,
                    )
                } else {
                    Modifier
                }
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = PlainDueSpacing.md, vertical = PlainDueSpacing.xs + 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = typography.labelMd,
            color = if (selected) colors.onSurface else colors.mutedText,
            maxLines = 1,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CurrencyPickerDialog(
    currentCurrency: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography
    var selectedCurrency by rememberSaveable(currentCurrency) { mutableStateOf(currentCurrency) }

    PlainFlatDialog(onDismissRequest = onDismiss) {
        Text(
            text = "Currency Unit",
            style = typography.titleMd,
            color = colors.onSurface,
        )
        Spacer(modifier = Modifier.height(PlainDueSpacing.md))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
        ) {
            CURRENCY_OPTIONS.forEach { symbol ->
                PlainFilterPill(
                    label = symbol,
                    selected = selectedCurrency == symbol,
                    isMonospace = true,
                    onClick = { selectedCurrency = symbol },
                )
            }
        }

        Spacer(modifier = Modifier.height(PlainDueSpacing.lg))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm, Alignment.End),
        ) {
            PlainSecondaryButton(text = "Cancel", onClick = onDismiss)
            PlainPrimaryButton(
                text = "Apply",
                onClick = { onSelect(selectedCurrency) },
            )
        }
    }
}

@Composable
private fun ResponsiveRow(
    label: String,
    controls: @Composable () -> Unit,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography

    SubcomposeLayout(modifier = Modifier.fillMaxWidth()) { constraints ->
        val loose = constraints.copy(minWidth = 0)
        val labelPlaceable = subcompose("label") {
            Text(
                text = label,
                style = typography.bodyMd,
                color = colors.onSurface,
                maxLines = 1,
            )
        }.first().measure(loose)

        val controlsPlaceable = subcompose("controls", controls)
            .first()
            .measure(loose)

        val gapPx = PlainDueSpacing.md.roundToPx()
        val fitsRow = labelPlaceable.width + gapPx + controlsPlaceable.width <= constraints.maxWidth

        if (fitsRow) {
            val height = maxOf(labelPlaceable.height, controlsPlaceable.height)
            layout(constraints.maxWidth, height) {
                labelPlaceable.placeRelative(0, (height - labelPlaceable.height) / 2)
                controlsPlaceable.placeRelative(
                    constraints.maxWidth - controlsPlaceable.width,
                    (height - controlsPlaceable.height) / 2,
                )
            }
        } else {
            val vGapPx = PlainDueSpacing.sm.roundToPx()
            val height = labelPlaceable.height + vGapPx + controlsPlaceable.height
            layout(constraints.maxWidth, height) {
                labelPlaceable.placeRelative(0, 0)
                controlsPlaceable.placeRelative(0, labelPlaceable.height + vGapPx)
            }
        }
    }
}
