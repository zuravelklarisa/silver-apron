package com.Towbive9.Kammel.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.Towbive9.Kammel.core.theme.AppPalette

@Composable
fun GaugeBar(
    fraction: Float,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 140),
        label = "gaugeFraction"
    )
    val shape = RoundedCornerShape(5.dp)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .background(AppPalette.BackgroundRaised, shape)
    ) {
        Box(
            modifier = Modifier
                .width(maxWidth * animated)
                .fillMaxHeight()
                .background(Brush.horizontalGradient(gradient), shape)
        )
    }
}
