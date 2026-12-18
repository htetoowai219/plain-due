package com.plainsuite.plaindue.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.plainsuite.plaindue.theme.PlainDueShapeTokens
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
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .clip(PlainDueShapeTokens.lg)
                .background(colors.surface)
                .border(
                    border = BorderStroke(PlainDueSpacing.borderWidth, colors.border),
                    shape = PlainDueShapeTokens.lg,
                )
                .padding(PlainDueSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.md),
        ) {
            Text(
                text = title,
                style = typography.headlineMd,
                color = colors.onSurface,
            )
            Text(
                text = message,
                style = typography.bodySm,
                color = colors.mutedText,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = PlainDueSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(PlainDueShapeTokens.md)
                        .background(confirmColor)
                        .clickable(onClick = onConfirm)
                        .padding(vertical = PlainDueSpacing.md),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = confirmLabel,
                        style = typography.labelMd,
                        color = confirmTextColor,
                    )
                }

                if (secondaryActionLabel != null && onSecondaryAction != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(PlainDueShapeTokens.md)
                            .border(
                                border = BorderStroke(PlainDueSpacing.borderWidth, colors.border),
                                shape = PlainDueShapeTokens.md,
                            )
                            .clickable(onClick = onSecondaryAction)
                            .padding(vertical = PlainDueSpacing.md),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = secondaryActionLabel,
                            style = typography.labelMd,
                            color = colors.onSurface,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(PlainDueShapeTokens.md)
                        .clickable(onClick = onDismiss)
                        .padding(vertical = PlainDueSpacing.sm),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Cancel",
                        style = typography.labelMd,
                        color = colors.mutedText,
                    )
                }
            }
        }
    }
}
