package com.plainsuite.plaindue.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.plainsuite.plaindue.data.local.DueItemEntity
import com.plainsuite.plaindue.data.model.CategoryFilter
import com.plainsuite.plaindue.domain.DueItemDisplay
import com.plainsuite.plaindue.theme.PlainDueSpacing
import com.plainsuite.plaindue.theme.PlainDueTheme
import com.plainsuite.plaindue.ui.components.DueItemCard
import com.plainsuite.plaindue.ui.components.PlainCard
import com.plainsuite.plaindue.ui.components.PlainFab
import com.plainsuite.plaindue.ui.components.PlainFilterPill
import com.plainsuite.plaindue.ui.components.PlainIconButton
import com.plainsuite.plaindue.ui.components.PlainTopBar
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val isWide = maxWidth >= 600.dp
            val containerMaxWidth = if (isWide) 880.dp else 560.dp

            Box(
                modifier = Modifier
                    .widthIn(max = containerMaxWidth)
                    .fillMaxSize(),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    PlainTopBar(
                        title = "Plain Due",
                        actions = {
                            PlainIconButton(
                                icon = PlainDueIcons.Settings,
                                contentDescription = "Settings",
                                onClick = onOpenSettings,
                            )
                        },
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = PlainDueSpacing.lg)
                            .padding(bottom = PlainDueSpacing.md),
                        horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
                    ) {
                        CategoryFilter.entries.forEach { filter ->
                            PlainFilterPill(
                                label = filter.label,
                                selected = filter == selectedFilter,
                                onClick = { onSelectFilter(filter) },
                            )
                        }
                    }

                    if (items.isEmpty()) {
                        EmptyListState(
                            isTotallyEmpty = totalItemCount == 0,
                            selectedFilter = selectedFilter,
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
                                bottom = 96.dp,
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
                                bottom = 96.dp,
                            ),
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
                    }
                }

                PlainFab(
                    onClick = onAddItem,
                    contentDescription = "Add item",
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(PlainDueSpacing.lg),
                )
            }
        }
    }
}

@Composable
private fun EmptyListState(
    isTotallyEmpty: Boolean,
    selectedFilter: CategoryFilter,
    modifier: Modifier = Modifier,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        PlainCard(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(PlainDueSpacing.xl),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
            ) {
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
                        "Tap + to track a subscription, warranty, or date."
                    } else {
                        "Items added to this category will appear here."
                    },
                    style = typography.bodySm,
                    color = colors.mutedText,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
