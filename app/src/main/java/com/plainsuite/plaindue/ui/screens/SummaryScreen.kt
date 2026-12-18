package com.plainsuite.plaindue.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.plainsuite.plaindue.data.local.DueItemEntity
import com.plainsuite.plaindue.domain.DueScheduleCalculator
import com.plainsuite.plaindue.domain.SummaryMetrics
import com.plainsuite.plaindue.theme.PlainDueShapeTokens
import com.plainsuite.plaindue.theme.PlainDueSpacing
import com.plainsuite.plaindue.theme.PlainDueTheme
import com.plainsuite.plaindue.ui.components.FlatConfirmDialog

@Composable
fun SummaryScreen(
    metrics: SummaryMetrics,
    onEditItem: (DueItemEntity) -> Unit,
    onClearExpired: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography
    var showClearDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PlainDueSpacing.lg)
                .padding(bottom = PlainDueSpacing.xxl),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = PlainDueSpacing.lg, bottom = PlainDueSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Summary",
                    style = typography.headlineLg,
                    color = colors.onBackground,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.lg)) {
                // Hero Metric Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(PlainDueShapeTokens.lg)
                        .background(colors.surface)
                        .border(
                            border = BorderStroke(PlainDueSpacing.borderWidth, colors.border),
                            shape = PlainDueShapeTokens.lg,
                        )
                        .padding(PlainDueSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
                ) {
                    Text(
                        text = "Monthly Subscriptions",
                        style = typography.labelMd,
                        color = colors.mutedText,
                        modifier = Modifier.padding(bottom = PlainDueSpacing.xs),
                    )
                    Text(
                        text = "${
                            DueScheduleCalculator.formatCurrency(
                                metrics.monthlySubscriptionsCents,
                                metrics.currencySymbol,
                            )
                        } / mo",
                        style = typography.monoLg,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Yearly: ${
                            DueScheduleCalculator.formatCurrency(
                                metrics.yearlySubscriptionsCents,
                                metrics.currencySymbol,
                            )
                        }",
                        style = typography.monoSm,
                        color = colors.mutedText,
                    )
                }

                // 2-Column Status Grid
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.md),
                ) {
                    val hasDueSoon = metrics.dueThisWeekCount > 0
                    val dueBorder = if (hasDueSoon) colors.warning else colors.border
                    val dueBadgeBg = if (hasDueSoon) colors.warning else colors.background
                    val dueBadgeText = if (hasDueSoon) colors.onWarning else colors.mutedText

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(PlainDueShapeTokens.lg)
                            .background(colors.surface)
                            .border(
                                border = BorderStroke(PlainDueSpacing.borderWidth, dueBorder),
                                shape = PlainDueShapeTokens.lg,
                            )
                            .padding(PlainDueSpacing.lg),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Due This Week",
                            style = typography.labelMd,
                            color = colors.mutedText,
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = PlainDueSpacing.md)
                                .clip(PlainDueShapeTokens.full)
                                .background(dueBadgeBg)
                                .then(
                                    if (hasDueSoon) {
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
                                .padding(
                                    horizontal = PlainDueSpacing.md,
                                    vertical = PlainDueSpacing.xs,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = metrics.dueThisWeekCount.toString(),
                                style = typography.monoBase,
                                color = dueBadgeText,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(PlainDueShapeTokens.lg)
                            .background(colors.surface)
                            .border(
                                border = BorderStroke(PlainDueSpacing.borderWidth, colors.primary),
                                shape = PlainDueShapeTokens.lg,
                            )
                            .padding(PlainDueSpacing.lg),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Active Trackers",
                            style = typography.labelMd,
                            color = colors.mutedText,
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = PlainDueSpacing.md)
                                .clip(PlainDueShapeTokens.full)
                                .background(colors.primary)
                                .padding(
                                    horizontal = PlainDueSpacing.md,
                                    vertical = PlainDueSpacing.xs,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = metrics.activeTrackersCount.toString(),
                                style = typography.monoBase,
                                color = colors.onPrimary,
                            )
                        }
                    }
                }

                // Past & Expired Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = PlainDueSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.md),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Past & Expired",
                            style = typography.labelMd,
                            color = colors.mutedText,
                        )
                        if (metrics.expiredItems.isNotEmpty()) {
                            Text(
                                text = "Clear",
                                style = typography.labelMd,
                                color = colors.mutedText,
                                modifier = Modifier
                                    .clip(PlainDueShapeTokens.sm)
                                    .clickable { showClearDialog = true }
                                    .padding(
                                        horizontal = PlainDueSpacing.sm,
                                        vertical = PlainDueSpacing.xs,
                                    ),
                            )
                        }
                    }

                    if (metrics.expiredItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(PlainDueShapeTokens.lg)
                                .background(colors.surface)
                                .border(
                                    border = BorderStroke(
                                        PlainDueSpacing.borderWidth,
                                        colors.border,
                                    ),
                                    shape = PlainDueShapeTokens.lg,
                                )
                                .padding(PlainDueSpacing.lg),
                        ) {
                            Text(
                                text = "No expired items",
                                style = typography.bodySm,
                                color = colors.mutedText,
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(PlainDueShapeTokens.lg)
                                .background(colors.surface)
                                .border(
                                    border = BorderStroke(
                                        PlainDueSpacing.borderWidth,
                                        colors.border,
                                    ),
                                    shape = PlainDueShapeTokens.lg,
                                ),
                        ) {
                            metrics.expiredItems.forEachIndexed { index, item ->
                                if (index > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(PlainDueSpacing.borderWidth)
                                            .background(colors.border),
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onEditItem(item.entity) }
                                        .padding(
                                            horizontal = PlainDueSpacing.lg,
                                            vertical = PlainDueSpacing.md,
                                        ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.md),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = item.entity.title,
                                            style = typography.bodyMd,
                                            color = colors.mutedText,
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
                                    Text(
                                        text = "Expired",
                                        style = typography.monoSm,
                                        color = colors.mutedText,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        FlatConfirmDialog(
            title = "Clear Expired Items",
            message = "Permanently remove ${metrics.expiredItems.size} past and expired item(s)?",
            confirmLabel = "Clear",
            confirmColor = colors.warning,
            confirmTextColor = colors.onWarning,
            onConfirm = {
                showClearDialog = false
                onClearExpired()
            },
            onDismiss = { showClearDialog = false },
        )
    }
}
