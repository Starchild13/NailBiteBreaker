package com.nailbitebreaker.core.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppWindowSizeClass {
    Compact,
    Medium,
    Expanded,
    Large,
    ExtraLarge
}

@Composable
fun rememberAppWindowSizeClass(): AppWindowSizeClass {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    return when {
        screenWidth < 600.dp -> AppWindowSizeClass.Compact
        screenWidth < 840.dp -> AppWindowSizeClass.Medium
        screenWidth < 1200.dp -> AppWindowSizeClass.Expanded
        screenWidth < 1600.dp -> AppWindowSizeClass.Large
        else -> AppWindowSizeClass.ExtraLarge
    }
}

fun getAdaptiveMaxWidth(sizeClass: AppWindowSizeClass): Dp {
    return when (sizeClass) {
        AppWindowSizeClass.Compact -> 600.dp
        AppWindowSizeClass.Medium -> 760.dp
        AppWindowSizeClass.Expanded -> 960.dp
        AppWindowSizeClass.Large -> 1200.dp
        AppWindowSizeClass.ExtraLarge -> 1440.dp
    }
}
