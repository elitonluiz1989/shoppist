package com.elitonluiz1989.shoppist.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity

enum class FontScaleTier {
    /** Standard system font scale (< 1.3x). */
    Normal,

    /** Enlarged system font scale (1.3x to < 1.7x). */
    Large,

    /** Extra-large system font scale (>= 1.7x, up to 2.0x on Android 14+). */
    ExtraLarge
}

object AccessibilityThresholds {
    const val LARGE_FONT_SCALE = 1.3f
    const val EXTRA_LARGE_FONT_SCALE = 1.7f
}

@Composable
fun rememberFontScaleTier(): FontScaleTier {
    val fontScale = LocalDensity.current.fontScale
    return when {
        fontScale >= AccessibilityThresholds.EXTRA_LARGE_FONT_SCALE -> FontScaleTier.ExtraLarge
        fontScale >= AccessibilityThresholds.LARGE_FONT_SCALE -> FontScaleTier.Large
        else -> FontScaleTier.Normal
    }
}

@Composable
fun isLargeFontScale(): Boolean = rememberFontScaleTier() != FontScaleTier.Normal
