package com.plainsuite.plaindue.ui.components

import android.os.Build
import android.view.ViewGroup
import android.view.WindowManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.plainsuite.plaindue.theme.PlainDueShapeTokens
import com.plainsuite.plaindue.theme.PlainDueSpacing
import com.plainsuite.plaindue.theme.PlainDueTheme
import com.plainsuite.plaindue.ui.icons.PlainDueIcons

private const val STATE_CHANGE_MS = 100

@Composable
fun PlainTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                horizontal = PlainDueSpacing.lg,
                vertical = PlainDueSpacing.md,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.sm),
        ) {
            if (navigationIcon != null) {
                navigationIcon()
            }
            Text(
                text = title,
                style = typography.headlineLg,
                color = colors.onBackground,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
            content = actions,
        )
    }
}

@Composable
fun PlainIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = PlainDueTheme.colors.mutedText,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(PlainDueShapeTokens.md)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun PlainFab(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = PlainDueIcons.Plus,
) {
    val colors = PlainDueTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier.size(56.dp),
        shape = PlainDueShapeTokens.lg,
        color = colors.actionSolid,
        contentColor = colors.onActionSolid,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
fun PlainCard(
    modifier: Modifier = Modifier,
    shape: Shape = PlainDueShapeTokens.lg,
    borderColor: Color = PlainDueTheme.colors.border,
    backgroundColor: Color = PlainDueTheme.colors.surface,
    contentPadding: PaddingValues = PaddingValues(PlainDueSpacing.lg),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PlainDueTheme.colors
    Surface(
        modifier = modifier,
        shape = shape,
        color = backgroundColor,
        contentColor = colors.onSurface,
        border = BorderStroke(PlainDueSpacing.borderWidth, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        val columnModifier = if (onClick != null) {
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(contentPadding)
        } else {
            Modifier
                .fillMaxWidth()
                .padding(contentPadding)
        }
        Column(modifier = columnModifier, content = content)
    }
}

@Composable
fun PlainFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isMonospace: Boolean = false,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography
    val bgColor by animateColorAsState(
        targetValue = if (selected) colors.surface else colors.background,
        animationSpec = tween(STATE_CHANGE_MS),
        label = "pillBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.border,
        animationSpec = tween(STATE_CHANGE_MS),
        label = "pillBorder",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) colors.onSurface else colors.mutedText,
        animationSpec = tween(STATE_CHANGE_MS),
        label = "pillText",
    )

    Box(
        modifier = modifier
            .height(32.dp)
            .clip(PlainDueShapeTokens.full)
            .background(bgColor)
            .border(PlainDueSpacing.borderWidth, borderColor, PlainDueShapeTokens.full)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = PlainDueSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (isMonospace) typography.monoSm else typography.labelMd,
            color = textColor,
            maxLines = 1,
        )
    }
}

@Composable
fun PlainSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlainDueTheme.colors
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.primary else colors.border,
        animationSpec = tween(STATE_CHANGE_MS),
        label = "switchTrack",
    )

    Box(
        modifier = modifier
            .width(44.dp)
            .height(24.dp)
            .clip(PlainDueShapeTokens.full)
            .background(trackColor)
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = if (checked) 20.dp else 0.dp)
                .size(20.dp)
                .clip(PlainDueShapeTokens.full)
                .background(colors.onPrimary),
        )
    }
}

@Composable
fun PlainPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 44.dp,
    containerColor: Color = PlainDueTheme.colors.actionSolid,
    contentColor: Color = PlainDueTheme.colors.onActionSolid,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = PlainDueShapeTokens.md,
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = colors.surface,
            disabledContentColor = colors.mutedText,
        ),
        contentPadding = PaddingValues(horizontal = PlainDueSpacing.lg),
    ) {
        Text(text = text, style = typography.labelMd)
    }
}

@Composable
fun PlainSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
    borderColor: Color = PlainDueTheme.colors.border,
    contentColor: Color = PlainDueTheme.colors.onSurface,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(height),
        shape = PlainDueShapeTokens.md,
        border = BorderStroke(PlainDueSpacing.borderWidth, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.surface,
            contentColor = contentColor,
        ),
        contentPadding = PaddingValues(horizontal = PlainDueSpacing.lg),
    ) {
        Text(text = text, style = typography.labelMd)
    }
}

@Composable
fun PlainDivider(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(PlainDueSpacing.borderWidth)
            .background(PlainDueTheme.colors.border),
    )
}

@Composable
fun PlainFlatDialog(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PlainDueTheme.colors
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val dialogView = LocalView.current
        SideEffect {
            val window = (dialogView.parent as? DialogWindowProvider)?.window
            if (window != null) {
                window.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                WindowCompat.setDecorFitsSystemWindows(window, false)
                window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN)
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                @Suppress("DEPRECATION")
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    window.attributes = window.attributes.apply {
                        fitInsetsTypes = 0
                    }
                }
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.isAppearanceLightStatusBars = !colors.isDark
                insetsController.isAppearanceLightNavigationBars = !colors.isDark
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background.copy(alpha = 0.85f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                )
                .imePadding()
                .padding(horizontal = PlainDueSpacing.lg),
            contentAlignment = Alignment.Center,
        ) {
            PlainCard(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                contentPadding = PaddingValues(PlainDueSpacing.lg),
                content = content,
            )
        }
    }
}
