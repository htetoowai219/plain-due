package com.plainsuite.plaindue.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.plainsuite.plaindue.data.local.DueItemEntity
import com.plainsuite.plaindue.data.model.CategoryFilter
import com.plainsuite.plaindue.domain.DueItemDisplay
import com.plainsuite.plaindue.theme.PlainDueShapeTokens
import com.plainsuite.plaindue.theme.PlainDueSpacing
import com.plainsuite.plaindue.theme.PlainDueTheme
import com.plainsuite.plaindue.ui.components.DueItemCard
import com.plainsuite.plaindue.ui.icons.PlainDueIcons

@Composable
fun UpcomingListScreen(
    items: List<DueItemDisplay>,
    totalItemCount: Int,
    selectedFilter: CategoryFilter,
    onSelectFilter: (CategoryFilter) -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (DueItemEntity) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val isWide = maxWidth >= 600.dp
            val containerMaxWidth = if (isWide) 880.dp else 560.dp

            Column(
                modifier = Modifier
                    .widthIn(max = containerMaxWidth)
                    .fillMaxSize(),
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = PlainDueSpacing.lg,
                            end = PlainDueSpacing.sm,
                            top = PlainDueSpacing.lg,
                            bottom = PlainDueSpacing.md,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Plain Due",
                        style = typography.headlineLg,
                        color = colors.onBackground,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(PlainDueShapeTokens.md)
                                .clickable(onClick = onAddItem),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = PlainDueIcons.Plus,
                                contentDescription = "Add item",
                                tint = colors.mutedText,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(PlainDueShapeTokens.md)
                                .clickable(onClick = onOpenSettings),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = PlainDueIcons.Settings,
                                contentDescription = "Settings",
                                tint = colors.mutedText,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Category Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = PlainDueSpacing.lg)
                        .padding(bottom = PlainDueSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
                ) {
                    CategoryFilter.entries.forEach { filter ->
                        val isActive = filter == selectedFilter
                        val borderColor = if (isActive) colors.primary else colors.border
                        val textColor = if (isActive) colors.onSurface else colors.mutedText

                        Box(
                            modifier = Modifier
                                .clip(PlainDueShapeTokens.full)
                                .background(colors.surface)
                                .border(
                                    border = BorderStroke(PlainDueSpacing.borderWidth, borderColor),
                                    shape = PlainDueShapeTokens.full,
                                )
                                .clickable { onSelectFilter(filter) }
                                .padding(
                                    horizontal = PlainDueSpacing.lg,
                                    vertical = PlainDueSpacing.xs + 2.dp,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = filter.label,
                                style = typography.labelMd,
                                color = textColor,
                            )
                        }
                    }
                }

                // List or Empty State
                if (items.isEmpty()) {
                    EmptyListState(
                        isTotallyEmpty = totalItemCount == 0,
                        selectedFilter = selectedFilter,
                        onAddItem = onAddItem,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = PlainDueSpacing.lg),
                    )
                } else if (isWide) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = PlainDueSpacing.lg,
                            end = PlainDueSpacing.lg,
                            top = PlainDueSpacing.xs,
                            bottom = PlainDueSpacing.xxl,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.md),
                    ) {
                        items(
                            items = items,
                            key = { it.entity.id },
                        ) { display ->
                            DueItemCard(
                                item = display,
                                onClick = { onEditItem(display.entity) },
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = PlainDueSpacing.lg,
                            end = PlainDueSpacing.lg,
                            top = PlainDueSpacing.xs,
                            bottom = PlainDueSpacing.xxl,
                        ),
                        verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.lg),
                    ) {
                        items(
                            items = items,
                            key = { it.entity.id },
                        ) { display ->
                            DueItemCard(
                                item = display,
                                onClick = { onEditItem(display.entity) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyListState(
    isTotallyEmpty: Boolean,
    selectedFilter: CategoryFilter,
    onAddItem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .clip(PlainDueShapeTokens.lg)
                .background(colors.surface)
                .border(
                    border = BorderStroke(PlainDueSpacing.borderWidth, colors.border),
                    shape = PlainDueShapeTokens.lg,
                )
                .padding(PlainDueSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
        ) {
            Icon(
                imageVector = PlainDueIcons.Hourglass,
                contentDescription = null,
                tint = colors.mutedText,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.height(PlainDueSpacing.xs))
            Text(
                text = if (isTotallyEmpty) {
                    "No due items yet"
                } else {
                    "No ${selectedFilter.label.lowercase()} yet"
                },
                style = typography.titleMd,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (isTotallyEmpty) {
                    "Track subscriptions, warranties, expiries, and upcoming dates."
                } else {
                    "Items added to this category will appear here."
                },
                style = typography.bodySm,
                color = colors.mutedText,
                textAlign = TextAlign.Center,
            )
            if (isTotallyEmpty) {
                Spacer(modifier = Modifier.height(PlainDueSpacing.xs))
                Box(
                    modifier = Modifier
                        .clip(PlainDueShapeTokens.md)
                        .background(colors.actionSolid)
                        .clickable(onClick = onAddItem)
                        .padding(
                            horizontal = PlainDueSpacing.lg,
                            vertical = PlainDueSpacing.sm + 2.dp,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Add Item",
                        style = typography.labelMd,
                        color = colors.onActionSolid,
                    )
                }
            }
        }
    }
}
