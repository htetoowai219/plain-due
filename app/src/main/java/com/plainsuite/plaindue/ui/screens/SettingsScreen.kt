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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.plainsuite.plaindue.ui.components.PlainIconButton
import com.plainsuite.plaindue.ui.components.PlainTopBar
import com.plainsuite.plaindue.ui.icons.PlainDueIcons
import kotlinx.coroutines.delay
import java.time.LocalDate

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    pendingImport: PendingImport?,
    statusMessage: String?,
    onBack: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectReminderDays: (Int) -> Unit,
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
                verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xl),
            ) {
                // About Plain Due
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
                                text = "v${BuildConfig.VERSION_NAME} · ${stringResource(R.string.suite_name)} · Offline",
                                style = typography.monoSm,
                                color = colors.mutedText,
                            )
                        }
                    }
                }

                // Appearance
                Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm)) {
                    SettingsSectionLabel("Appearance")
                    PlainCard(
                        contentPadding = PaddingValues(
                            horizontal = PlainDueSpacing.lg,
                            vertical = PlainDueSpacing.md,
                        ),
                    ) {
                        ResponsiveSettingRow(
                            label = "Theme",
                            controls = {
                                Row(
                                    modifier = Modifier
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
                                        )
                                    }
                                }
                            },
                        )
                    }
                }

                // Reminders
                Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm)) {
                    SettingsSectionLabel("Reminders")
                    PlainCard(
                        contentPadding = PaddingValues(
                            horizontal = PlainDueSpacing.lg,
                            vertical = PlainDueSpacing.md,
                        ),
                    ) {
                        ResponsiveSettingRow(
                            label = "Default Reminder",
                            controls = {
                                Row(
                                    modifier = Modifier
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
                                    ReminderLeadTime.entries.forEach { lead ->
                                        SegmentedPolarityPill(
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
                }

                // Local Backup
                Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm)) {
                    SettingsSectionLabel("Local Backup")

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
                                style = typography.titleMd,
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
                                style = typography.titleMd,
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

                    Text(
                        text = "Plain Due stores everything locally. Export regularly to keep your backup safe.",
                        style = typography.bodySm,
                        color = colors.mutedText,
                        modifier = Modifier.padding(
                            horizontal = PlainDueSpacing.xs,
                            vertical = PlainDueSpacing.xs,
                        ),
                    )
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

    if (pendingImport != null) {
        ImportBackupDialog(
            itemCount = pendingImport.itemCount,
            onConfirm = onConfirmImport,
            onDismiss = onCancelImport,
        )
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography
    Text(
        text = text,
        style = typography.labelMd,
        color = colors.mutedText,
        modifier = Modifier.padding(horizontal = PlainDueSpacing.xs),
    )
}

@Composable
private fun SegmentedPolarityPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isMonospace: Boolean = false,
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
            .padding(horizontal = PlainDueSpacing.md, vertical = PlainDueSpacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (isMonospace) typography.monoSm else typography.labelMd,
            color = if (selected) colors.onSurface else colors.mutedText,
            maxLines = 1,
        )
    }
}

@Composable
private fun ResponsiveSettingRow(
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
                style = typography.titleMd,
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
