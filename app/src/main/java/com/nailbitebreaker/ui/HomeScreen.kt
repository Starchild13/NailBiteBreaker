package com.nailbitebreaker.ui

import androidx.compose.runtime.Composable

@Composable
fun HomeScreen(
    onNavigateToCoach: () -> Unit,
    onNavigateToBreathe: () -> Unit,
    onNavigateToPaywall: () -> Unit
) {
    com.nailbitebreaker.feature.home.HomeScreen(
        onNavigateToCoach = onNavigateToCoach,
        onNavigateToBreathe = onNavigateToBreathe,
        onNavigateToPaywall = onNavigateToPaywall
    )
}
