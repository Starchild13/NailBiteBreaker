package com.nailbitebreaker.ui

sealed class Screen(val route: String) {
    object Main : Screen("home")
    object Paywall : Screen("tip_jar")
    object Progress : Screen("progress")
    object Breathe : Screen("breathe")
    object Social : Screen("social_chat")
    object ReactionGame : Screen("reaction_game")
    object PatternGame : Screen("pattern_game")
    object CopingTools : Screen("coping_tools")
    object Games : Screen("games")
    object Mirror : Screen("mirror")
    object FingerTapping : Screen("finger_tapping")
}
