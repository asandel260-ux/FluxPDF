package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance

/** WCAG 2.x contrast ratio between two opaque colours. */
fun contrast(a: Color, b: Color): Float {
    val x = a.luminance()
    val y = b.luminance()
    return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
}

/**
 * The same hue, darkened in Oklab only as far as needed for white content on it to reach [ratio].
 * Oklab keeps the perceived hue steady while lightness changes.
 */
fun Color.underWhite(ratio: Float = 4.5f): Color {
    val lab = convert(ColorSpaces.Oklab)
    var lightness = lab.red
    var result = this
    while (contrast(Color.White, result) < ratio && lightness > 0f) {
        lightness -= 0.01f
        result = Color(lightness.coerceAtLeast(0f), lab.green, lab.blue, lab.alpha, ColorSpaces.Oklab)
            .convert(ColorSpaces.Srgb)
    }
    return result
}
