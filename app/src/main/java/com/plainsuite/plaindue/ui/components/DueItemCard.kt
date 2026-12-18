package com.plainsuite.plaindue.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import com.plainsuite.plaindue.domain.DueItemDisplay
import com.plainsuite.plaindue.theme.PlainDueShapeTokens
import com.plainsuite.plaindue.theme.PlainDueSpacing
import com.plainsuite.plaindue.theme.PlainDueTheme

@Composable
fun DueItemCard(
    item: DueItemDisplay,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography

    val cardBorderColor = if (item.isDueSoon) colors.warning else colors.border
    val titleColor = if (item.isExpired) colors.mutedText else colors.onSurface
    val hairlineFillColor = if (item.isDueSoon) colors.warning else colors.primary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(PlainDueShapeTokens.lg)
            .background(colors.surface)
            .border(
                border = BorderStroke(PlainDueSpacing.borderWidth, cardBorderColor),
                shape = PlainDueShapeTokens.lg,
            )
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(PlainDueSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.md),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
            ) {
                Text(
                    text = item.entity.title,
                    style = typography.titleMd,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.metadataLine,
                    style = typography.monoSm,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            when {
                item.isDueSoon -> {
                    Box(
                        modifier = Modifier
                            .clip(PlainDueShapeTokens.full)
                            .background(colors.warning)
                            .padding(
                                horizontal = PlainDueSpacing.sm,
                                vertical = PlainDueSpacing.xs,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = item.countdownLabel,
                            style = typography.monoSm,
                            color = colors.onWarning,
                        )
                    }
                }

                item.isExpired -> {
                    Text(
                        text = item.countdownLabel,
                        style = typography.monoMd,
                        color = colors.mutedText,
                    )
                }

                else -> {
                    Text(
                        text = item.countdownLabel,
                        style = typography.monoBase,
                        color = colors.onSurface,
                    )
                }
            }
        }

        // 2.dp bottom edge progress hairline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(PlainDueSpacing.hairlineHeight)
                .background(colors.border),
        ) {
            if (!item.isExpired && item.progressRatio > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.progressRatio.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(hairlineFillColor),
                )
            }
        }
    }
}
