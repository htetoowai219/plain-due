package com.plainsuite.plaindue.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object PlainDueSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp

    val borderWidth = 1.dp
    val hairlineHeight = 2.dp
    val iconStrokeWidth = 1.5.dp
    val cardRadius = 16.dp
    val controlRadius = 12.dp
    val smallRadius = 6.dp
}

object PlainDueShapeTokens {
    val sm = RoundedCornerShape(PlainDueSpacing.smallRadius)
    val md = RoundedCornerShape(PlainDueSpacing.controlRadius)
    val lg = RoundedCornerShape(PlainDueSpacing.cardRadius)
    val full = CircleShape
}

val PlainDueMaterialShapes = Shapes(
    small = PlainDueShapeTokens.sm,
    medium = PlainDueShapeTokens.md,
    large = PlainDueShapeTokens.lg,
    extraLarge = PlainDueShapeTokens.lg,
)
