package com.plainsuite.plaindue.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.plainsuite.plaindue.data.model.ThemeMode

object PlainDueTheme {
    val colors: PlainDueColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPlainDueColors.current

    val typography: PlainDueTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalPlainDueTypography.current
}

@Composable
fun PlainDueTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colors = if (useDark) DarkPlainDueColors else LightPlainDueColors
    val typography = PlainDueTypography()

    val materialColorScheme = if (useDark) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            secondary = colors.secondary,
            onSecondary = colors.onSecondary,
            background = colors.background,
            onBackground = colors.onBackground,
            surface = colors.surface,
            onSurface = colors.onSurface,
            surfaceVariant = colors.navSurface,
            onSurfaceVariant = colors.mutedText,
            outline = colors.border,
            outlineVariant = colors.border,
            error = colors.warning,
            onError = colors.onWarning,
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            secondary = colors.secondary,
            onSecondary = colors.onSecondary,
            background = colors.background,
            onBackground = colors.onBackground,
            surface = colors.surface,
            onSurface = colors.onSurface,
            surfaceVariant = colors.navSurface,
            onSurfaceVariant = colors.mutedText,
            outline = colors.border,
            outlineVariant = colors.border,
            error = colors.warning,
            onError = colors.onWarning,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !useDark
                controller.isAppearanceLightNavigationBars = !useDark
            }
        }
    }

    CompositionLocalProvider(
        LocalPlainDueColors provides colors,
        LocalPlainDueTypography provides typography,
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = typography.toMaterialTypography(),
            shapes = PlainDueMaterialShapes,
            content = content,
        )
    }
}
