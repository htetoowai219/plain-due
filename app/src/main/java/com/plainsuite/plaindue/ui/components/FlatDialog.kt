package com.plainsuite.plaindue.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.plainsuite.plaindue.data.backup.ImportMode
import com.plainsuite.plaindue.theme.PlainDueSpacing
import com.plainsuite.plaindue.theme.PlainDueTheme

@Composable
fun FlatConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmColor: Color = PlainDueTheme.colors.actionSolid,
    confirmTextColor: Color = PlainDueTheme.colors.onActionSolid,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography

    PlainFlatDialog(onDismissRequest = onDismiss) {
        Text(
            text = title,
            style = typography.titleMd,
            color = colors.onSurface,
        )
        Spacer(modifier = Modifier.height(PlainDueSpacing.xs))
        Text(
            text = message,
            style = typography.bodySm,
            color = colors.mutedText,
        )
        Spacer(modifier = Modifier.height(PlainDueSpacing.lg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm, Alignment.End),
        ) {
            PlainSecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
            )
            PlainPrimaryButton(
                text = confirmLabel,
                onClick = onConfirm,
                containerColor = confirmColor,
                contentColor = confirmTextColor,
            )
        }
    }
}

@Composable
fun ImportBackupDialog(
    itemCount: Int,
    onConfirm: (ImportMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography
    var mode by rememberSaveable { mutableStateOf(ImportMode.MERGE) }

    val countLabel = if (itemCount == 1) "1 item" else "$itemCount items"

    PlainFlatDialog(onDismissRequest = onDismiss) {
        Text(
            text = "Import Backup",
            style = typography.titleMd,
            color = colors.onSurface,
        )
        Spacer(modifier = Modifier.height(PlainDueSpacing.xs))
        Text(
            text = countLabel,
            style = typography.monoSm,
            color = colors.primary,
        )
        Spacer(modifier = Modifier.height(PlainDueSpacing.lg))
        Text(
            text = "Import mode",
            style = typography.labelMd,
            color = colors.mutedText,
        )
        Spacer(modifier = Modifier.height(PlainDueSpacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm)) {
            PlainFilterPill(
                label = "Merge",
                selected = mode == ImportMode.MERGE,
                onClick = { mode = ImportMode.MERGE },
            )
            PlainFilterPill(
                label = "Replace",
                selected = mode == ImportMode.REPLACE,
                onClick = { mode = ImportMode.REPLACE },
            )
        }
        Spacer(modifier = Modifier.height(PlainDueSpacing.lg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm, Alignment.End),
        ) {
            PlainSecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
            )
            PlainPrimaryButton(
                text = "Import",
                onClick = { onConfirm(mode) },
            )
        }
    }
}
