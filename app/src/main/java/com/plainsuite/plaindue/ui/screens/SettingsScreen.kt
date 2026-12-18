package com.plainsuite.plaindue.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.plainsuite.plaindue.ui.components.FlatConfirmDialog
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
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = PlainDueSpacing.sm,
                        end = PlainDueSpacing.lg,
                        top = PlainDueSpacing.lg,
                        bottom = PlainDueSpacing.md,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(PlainDueShapeTokens.md)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = PlainDueIcons.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.mutedText,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = "Settings",
                    style = typography.headlineLg,
                    color = colors.onBackground,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PlainDueSpacing.lg)
                    .padding(bottom = PlainDueSpacing.xxl),
                verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.lg),
            ) {
                // About Header with Bordered App Icon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(PlainDueShapeTokens.lg)
                        .background(colors.surface)
                        .border(
                            border = BorderStroke(PlainDueSpacing.borderWidth, colors.border),
                            shape = PlainDueShapeTokens.lg,
                        )
                        .padding(PlainDueSpacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.lg),
                ) {
                    Image(
                        painter = painterResource(
                            id = if (colors.isDark) {
                                R.drawable.ic_app_icon_dark
                            } else {
                                R.drawable.ic_app_icon_light
                            }
                        ),
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier.size(56.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs)) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = typography.titleMd,
                                color = colors.onSurface,
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = typography.monoSm,
                                color = colors.mutedText,
                            )
                        }
                        Text(
                            text = stringResource(R.string.suite_name),
                            style = typography.bodySm,
                            color = colors.mutedText,
                        )
                    }
                }

                // Preferences Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(PlainDueShapeTokens.lg)
                        .background(colors.surface)
                        .border(
                            border = BorderStroke(PlainDueSpacing.borderWidth, colors.border),
                            shape = PlainDueShapeTokens.lg,
                        ),
                ) {
                    // Appearance
                    ResponsiveSettingRow(
                        label = "Appearance",
                        controls = {
                            Row(
                                modifier = Modifier
                                    .clip(PlainDueShapeTokens.full)
                                    .background(colors.background)
                                    .border(
                                        border = BorderStroke(
                                            PlainDueSpacing.borderWidth,
                                            colors.border,
                                        ),
                                        shape = PlainDueShapeTokens.full,
                                    )
                                    .padding(PlainDueSpacing.xs),
                                horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
                            ) {
                                ThemeMode.entries.forEach { mode ->
                                    val selected = mode == preferences.themeMode
                                    Box(
                                        modifier = Modifier
                                            .clip(PlainDueShapeTokens.full)
                                            .background(
                                                if (selected) colors.primary else colors.background,
                                            )
                                            .clickable { onSelectTheme(mode) }
                                            .padding(
                                                horizontal = PlainDueSpacing.sm + 2.dp,
                                                vertical = PlainDueSpacing.xs,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = mode.label,
                                            style = typography.labelMd,
                                            color = if (selected) {
                                                colors.onPrimary
                                            } else {
                                                colors.mutedText
                                            },
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        },
                    )

                    SettingsDivider()

                    // Default Reminder
                    ResponsiveSettingRow(
                        label = "Default Reminder",
                        controls = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
                            ) {
                                ReminderLeadTime.entries.forEach { lead ->
                                    val selected = lead.days == preferences.defaultReminderDays
                                    Box(
                                        modifier = Modifier
                                            .clip(PlainDueShapeTokens.full)
                                            .background(
                                                if (selected) colors.primary else colors.background,
                                            )
                                            .then(
                                                if (selected) {
                                                    Modifier
                                                } else {
                                                    Modifier.border(
                                                        border = BorderStroke(
                                                            PlainDueSpacing.borderWidth,
                                                            colors.border,
                                                        ),
                                                        shape = PlainDueShapeTokens.full,
                                                    )
                                                }
                                            )
                                            .clickable { onSelectReminderDays(lead.days) }
                                            .padding(
                                                horizontal = PlainDueSpacing.md,
                                                vertical = PlainDueSpacing.xs,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = lead.shortLabel,
                                            style = typography.monoSm,
                                            color = if (selected) {
                                                colors.onPrimary
                                            } else {
                                                colors.mutedText
                                            },
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        },
                    )

                    SettingsDivider()

                    // Currency Symbol
                    ResponsiveSettingRow(
                        label = "Currency",
                        controls = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
                            ) {
                                CURRENCY_OPTIONS.forEach { symbol ->
                                    val selected = symbol == preferences.currencySymbol
                                    Box(
                                        modifier = Modifier
                                            .clip(PlainDueShapeTokens.full)
                                            .background(
                                                if (selected) colors.primary else colors.background,
                                            )
                                            .then(
                                                if (selected) {
                                                    Modifier
                                                } else {
                                                    Modifier.border(
                                                        border = BorderStroke(
                                                            PlainDueSpacing.borderWidth,
                                                            colors.border,
                                                        ),
                                                        shape = PlainDueShapeTokens.full,
                                                    )
                                                }
                                            )
                                            .clickable { onSelectCurrency(symbol) }
                                            .padding(
                                                horizontal = PlainDueSpacing.md,
                                                vertical = PlainDueSpacing.xs,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = symbol,
                                            style = typography.monoSm,
                                            color = if (selected) {
                                                colors.onPrimary
                                            } else {
                                                colors.mutedText
                                            },
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        },
                    )
                }

                // Data Backup Actions
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(PlainDueShapeTokens.lg)
                        .background(colors.surface)
                        .border(
                            border = BorderStroke(PlainDueSpacing.borderWidth, colors.border),
                            shape = PlainDueShapeTokens.lg,
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val fileName = "plain-due-backup-${LocalDate.now()}.json"
                                exportLauncher.launch(fileName)
                            }
                            .padding(PlainDueSpacing.lg),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Export Data (JSON)",
                            style = typography.bodyMd,
                            color = colors.onSurface,
                        )
                        Icon(
                            imageVector = PlainDueIcons.Export,
                            contentDescription = null,
                            tint = colors.mutedText,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    SettingsDivider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            }
                            .padding(PlainDueSpacing.lg),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Import Backup",
                            style = typography.bodyMd,
                            color = colors.onSurface,
                        )
                        Icon(
                            imageVector = PlainDueIcons.Import,
                            contentDescription = null,
                            tint = colors.mutedText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                AnimatedVisibility(visible = statusMessage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(PlainDueShapeTokens.md)
                            .background(colors.surface)
                            .border(
                                border = BorderStroke(PlainDueSpacing.borderWidth, colors.primary),
                                shape = PlainDueShapeTokens.md,
                            )
                            .clickable(onClick = onDismissStatus)
                            .padding(
                                horizontal = PlainDueSpacing.lg,
                                vertical = PlainDueSpacing.md,
                            ),
                    ) {
                        Text(
                            text = statusMessage.orEmpty(),
                            style = typography.monoSm,
                            color = colors.primary,
                        )
                    }
                }
            }
        }
    }

    if (pendingImport != null) {
        FlatConfirmDialog(
            title = "Import Backup",
            message = "Found ${pendingImport.itemCount} item(s). Merge with existing items or replace everything?",
            confirmLabel = "Merge",
            confirmColor = colors.actionSolid,
            confirmTextColor = colors.onActionSolid,
            onConfirm = { onConfirmImport(ImportMode.MERGE) },
            secondaryActionLabel = "Replace",
            onSecondaryAction = { onConfirmImport(ImportMode.REPLACE) },
            onDismiss = onCancelImport,
        )
    }
}

/**
 * Places label and control pills on one row when there is room, and stacks them cleanly
 * on narrow (~360dp) screens or larger font scales so pills never wrap or clip.
 */
@Composable
private fun ResponsiveSettingRow(
    label: String,
    controls: @Composable () -> Unit,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(PlainDueSpacing.lg),
    ) {
        SubcomposeLayout { constraints ->
            val looseConstraints = constraints.copy(minWidth = 0)
            val labelPlaceable = subcompose("label") {
                Text(
                    text = label,
                    style = typography.bodyMd,
                    color = colors.onSurface,
                    maxLines = 1,
                )
            }.first().measure(looseConstraints)

            val controlsPlaceable = subcompose("controls", controls)
                .first()
                .measure(looseConstraints)

            val gapPx = PlainDueSpacing.md.roundToPx()
            val fitsSingleRow =
                labelPlaceable.width + gapPx + controlsPlaceable.width <= constraints.maxWidth

            if (fitsSingleRow) {
                val height = maxOf(labelPlaceable.height, controlsPlaceable.height)
                layout(constraints.maxWidth, height) {
                    labelPlaceable.placeRelative(
                        x = 0,
                        y = (height - labelPlaceable.height) / 2,
                    )
                    controlsPlaceable.placeRelative(
                        x = constraints.maxWidth - controlsPlaceable.width,
                        y = (height - controlsPlaceable.height) / 2,
                    )
                }
            } else {
                val verticalGapPx = PlainDueSpacing.sm.roundToPx()
                val height = labelPlaceable.height + verticalGapPx + controlsPlaceable.height
                layout(constraints.maxWidth, height) {
                    labelPlaceable.placeRelative(x = 0, y = 0)
                    controlsPlaceable.placeRelative(
                        x = 0,
                        y = labelPlaceable.height + verticalGapPx,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsDivider() {
    val colors = PlainDueTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(PlainDueSpacing.borderWidth)
            .background(colors.border),
    )
}
