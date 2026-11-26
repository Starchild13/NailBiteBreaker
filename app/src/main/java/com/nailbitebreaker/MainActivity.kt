package com.nailbitebreaker

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.nailbitebreaker.feature.exercise.BreathingExercise
import com.nailbitebreaker.feature.exercise.CopingToolsScreen
import com.nailbitebreaker.feature.exercise.FingerTappingExercise
import com.nailbitebreaker.feature.exercise.GamesScreen
import com.nailbitebreaker.feature.exercise.PatternMemoryGame
import com.nailbitebreaker.feature.exercise.ReactionGame
import com.nailbitebreaker.ui.HomeScreen
import com.nailbitebreaker.feature.mirror.MirrorScreen
import com.nailbitebreaker.feature.progress.ProgressScreen
import com.nailbitebreaker.feature.social.SocialChatScreen
import com.nailbitebreaker.ui.Screen
import com.nailbitebreaker.ui.TipJarScreen
import com.nailbitebreaker.ui.theme.NailBiteBreakerTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            NailBiteBreakerTheme {
                NailBiteBreakerApp()
            }
        }
    }
}

@Composable
private fun NailBiteBreakerApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            NavTab.entries.forEach { tab ->
                item(
                    icon = { Icon(imageVector = tab.icon, contentDescription = stringResource(tab.labelResId)) },
                    label = { Text(stringResource(tab.labelResId)) },
                    selected = currentRoute == tab.route,
                    onClick = {
                        if (currentRoute != tab.route) {
                            navController.navigate(tab.route) {
                                popUpTo(Screen.Main.route) { inclusive = true }
                            }
                        }
                    }
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            AppNavHost(navController = navController)
        }
    }
}

@Composable
private fun AppNavHost(navController: NavController) {
    val goHome = {
        navController.navigate(Screen.Main.route) {
            popUpTo(Screen.Main.route) { inclusive = true }
        }
    }

    NavHost(
        navController = navController as androidx.navigation.NavHostController,
        startDestination = Screen.Main.route
    ) {
        composable(Screen.Main.route) {
            HomeScreen(
                onNavigateToCoach = { navController.navigate(Screen.CopingTools.route) },
                onNavigateToBreathe = { navController.navigate(Screen.Breathe.route) },
                onNavigateToPaywall = { navController.navigate(Screen.Paywall.route) },
                onNavigateToTools = { navController.navigate(Screen.CopingTools.route) },
                onNavigateToGames = { navController.navigate(Screen.Games.route) },
                onNavigateToProgress = { navController.navigate(Screen.Progress.route) }
            )
        }
        composable(Screen.Breathe.route) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = goHome) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                    Text(
                        text = stringResource(com.nailbitebreaker.feature.exercise.R.string.tool_breathe_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(com.nailbitebreaker.feature.exercise.R.string.tool_breathe_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f)
                )
                Spacer(modifier = Modifier.height(32.dp))
                BreathingExercise(modifier = Modifier.fillMaxWidth())
            }
        }
        composable(Screen.ReactionGame.route) {
            ReactionGame(onBack = goHome)
        }
        composable(Screen.PatternGame.route) {
            PatternMemoryGame(onBack = goHome)
        }
        composable(Screen.CopingTools.route) {
            CopingToolsScreen(
                onNavigate = { route -> navController.navigate(route) },
                onBack = goHome
            )
        }
        composable(Screen.Games.route) {
            GamesScreen(
                onNavigate = { route -> navController.navigate(route) },
                onBack = goHome
            )
        }
        composable(Screen.Mirror.route) {
            MirrorScreen(onBack = goHome)
        }
        composable(Screen.FingerTapping.route) {
            FingerTappingExercise(onBack = goHome)
        }
        composable(Screen.Social.route) {
            SocialChatScreen(onBack = goHome)
        }
        composable(Screen.Progress.route) {
            ProgressScreen(onBack = goHome)
        }
        composable(Screen.Paywall.route) {
            TipJarScreen { navController.popBackStack() }
        }
    }
}

private enum class NavTab(
    val route: String,
    val icon: ImageVector,
    val labelResId: Int
) {
    HOME(Screen.Main.route, Icons.Filled.Home, R.string.nav_home),
    TOOLS(Screen.CopingTools.route, Icons.Filled.Build, R.string.nav_tools),
    GAMES(Screen.Games.route, Icons.Filled.SportsEsports, R.string.nav_games),
    PROGRESS(Screen.Progress.route, Icons.AutoMirrored.Filled.ShowChart, R.string.nav_progress)
}
