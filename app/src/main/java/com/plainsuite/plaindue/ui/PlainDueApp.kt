package com.plainsuite.plaindue.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.plainsuite.plaindue.theme.PlainDueTheme
import com.plainsuite.plaindue.ui.components.AddEditItemSheet
import com.plainsuite.plaindue.ui.components.BootSplashOverlay
import com.plainsuite.plaindue.ui.components.PlainDueBottomBar
import com.plainsuite.plaindue.ui.screens.SettingsScreen
import com.plainsuite.plaindue.ui.screens.SummaryScreen
import com.plainsuite.plaindue.ui.screens.UpcomingListScreen
import kotlinx.coroutines.delay

private object Routes {
    const val HOME = "home"
    const val SETTINGS = "settings"
}

@Composable
fun PlainDueApp(
    viewModel: MainViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showBootSplash by rememberSaveable { mutableStateOf(true) }
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.DUE) }
    val navController = rememberNavController()

    LaunchedEffect(uiState.isLoaded) {
        if (uiState.isLoaded && showBootSplash) {
            delay(550)
            showBootSplash = false
        }
    }

    PlainDueTheme(themeMode = uiState.preferences.themeMode) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PlainDueTheme.colors.background),
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                enterTransition = { fadeIn(tween(150)) },
                exitTransition = { fadeOut(tween(150)) },
            ) {
                composable(Routes.HOME) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) {
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    fadeIn(tween(100)) togetherWith fadeOut(tween(100))
                                },
                                label = "tab_transition",
                            ) { tab ->
                                when (tab) {
                                    AppTab.DUE -> UpcomingListScreen(
                                        items = uiState.filteredItems,
                                        totalItemCount = uiState.allDisplayItems.size,
                                        selectedFilter = uiState.selectedFilter,
                                        onSelectFilter = viewModel::selectFilter,
                                        onAddItem = viewModel::openAddSheet,
                                        onEditItem = viewModel::openEditSheet,
                                        onOpenSettings = {
                                            navController.navigate(Routes.SETTINGS) {
                                                launchSingleTop = true
                                            }
                                        },
                                    )

                                    AppTab.SUMMARY -> SummaryScreen(
                                        metrics = uiState.summaryMetrics,
                                        onEditItem = viewModel::openEditSheet,
                                        onClearExpired = viewModel::clearExpiredItems,
                                    )
                                }
                            }
                        }

                        PlainDueBottomBar(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it },
                        )
                    }
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        preferences = uiState.preferences,
                        pendingImport = uiState.pendingImport,
                        statusMessage = uiState.statusMessage,
                        onBack = { navController.popBackStack() },
                        onSelectTheme = viewModel::setThemeMode,
                        onSelectReminderDays = viewModel::setDefaultReminderDays,
                        onSelectCurrency = viewModel::setCurrencySymbol,
                        onExportUriSelected = viewModel::exportBackupToUri,
                        onImportUriSelected = viewModel::prepareImportFromUri,
                        onConfirmImport = viewModel::confirmImport,
                        onCancelImport = viewModel::cancelImport,
                        onDismissStatus = viewModel::clearStatusMessage,
                    )
                }
            }

            if (uiState.isSheetOpen) {
                AddEditItemSheet(
                    editingItem = uiState.editingItem,
                    defaultReminderDays = uiState.preferences.defaultReminderDays,
                    currencySymbol = uiState.preferences.currencySymbol,
                    onDismiss = viewModel::closeSheet,
                    onSave = viewModel::saveItem,
                    onDelete = viewModel::deleteItem,
                )
            }

            BootSplashOverlay(visible = showBootSplash)
        }
    }
}
