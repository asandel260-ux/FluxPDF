package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** A plain thin progress bar: no gaps, no end dots, and always visibly started. */
@Composable
fun SlimBar(fraction: Float, modifier: Modifier = Modifier) {
    Box(modifier.height(4.dp).clip(CircleShape).background(Color.Gray.copy(alpha = .4f))) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction.coerceIn(.03f, 1f)).clip(CircleShape).background(Pink))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlimSlider(
    value: Float, onValueChange: (Float) -> Unit, range: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier, onDone: (() -> Unit)? = null,
) {
    Slider(
        value, onValueChange, modifier,
        onValueChangeFinished = onDone,
        valueRange = range,
        thumb = { Box(Modifier.size(16.dp).clip(CircleShape).background(Pink)) },
        track = {
            SlimBar((value - range.start) / (range.endInclusive - range.start), Modifier.fillMaxWidth())
        },
    )
}
