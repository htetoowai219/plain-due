package com.plainsuite.plaindue.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.plainsuite.plaindue.R
import com.plainsuite.plaindue.theme.PlainDueSpacing
import com.plainsuite.plaindue.theme.PlainDueTheme

@Composable
fun BootSplashOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = PlainDueTheme.colors
    val typography = PlainDueTheme.typography

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 180)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = PlainDueSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(
                        id = if (colors.isDark) {
                            R.drawable.ic_boot_splash_dark
                        } else {
                            R.drawable.ic_boot_splash_light
                        }
                    ),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(88.dp),
                )
            }

            Column(
                modifier = Modifier.padding(bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(PlainDueSpacing.xs),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = typography.titleMd,
                    color = colors.onBackground,
                )
                Text(
                    text = stringResource(R.string.suite_name),
                    style = typography.labelMd,
                    color = colors.mutedText,
                )
            }
        }
    }
}
