package com.nailbitebreaker.feature.home

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.statusBarsPadding
import com.nailbitebreaker.core.model.getAdaptiveMaxWidth
import com.nailbitebreaker.core.model.rememberAppWindowSizeClass
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nailbitebreaker.feature.home.R

private val CoralButton = Color(0xFFFF7043)
private val Lavender = Color(0xFF9C89CC)
private val TealAccent = Color(0xFF4DB6AC)

private data class TriggerItem(
    val key: String,
    val labelResId: Int
)

private val TRIGGERS = listOf(
    TriggerItem("Work Stress", R.string.trigger_work_stress),
    TriggerItem("Boredom", R.string.trigger_boredom),
    TriggerItem("Watching TV", R.string.trigger_watching_tv),
    TriggerItem("Anxious", R.string.trigger_anxious),
    TriggerItem("Tired", R.string.trigger_tired),
    TriggerItem("Other", R.string.trigger_other)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    onNavigateToCoach: () -> Unit,
    onNavigateToBreathe: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    onNavigateToTools: () -> Unit = {},
    onNavigateToGames: () -> Unit = {},
    onNavigateToProgress: () -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    var selectedTrigger by remember { mutableStateOf(TRIGGERS[0].key) }
    var showFeedback by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showScoreDialog by remember { mutableStateOf(false) }

    val windowSizeClass = rememberAppWindowSizeClass()
    val maxWidth = getAdaptiveMaxWidth(windowSizeClass)

    val pulse = rememberInfiniteTransition(label = "urge_pulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    if (showLanguageDialog) {
        LanguageDialog(onDismiss = { showLanguageDialog = false })
    }

    if (showThemeDialog) {
        ThemeDialog(onDismiss = { showThemeDialog = false })
    }

    if (showScoreDialog) {
        AllGamesScoreHistoryDialog(onDismiss = { showScoreDialog = false })
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxWidth)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.bb_home_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showThemeDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BrightnessMedium,
                        contentDescription = stringResource(R.string.theme),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.theme), fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = { showLanguageDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = stringResource(R.string.language),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.language), fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🔥", fontSize = 36.sp)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = stringResource(R.string.streak_format, stats.currentStreak),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.bb_streak_details, stats.longestStreak, stats.todayCount),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.bb_triggers_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TRIGGERS.forEach { trigger ->
                val label = stringResource(trigger.labelResId)
                FilterChip(
                    selected = trigger.key == selectedTrigger,
                    onClick = { selectedTrigger = trigger.key },
                    label = { Text(label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .scale(pulseScale)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                CoralButton.copy(alpha = 0.20f),
                                CoralButton.copy(alpha = 0f)
                            )
                        ),
                        shape = CircleShape
                    )
            )

            Button(
                onClick = {
                    viewModel.reportUrge(selectedTrigger)
                    showFeedback = true
                    onNavigateToCoach()
                },
                modifier = Modifier
                    .size(148.dp)
                    .scale(pulseScale)
                    .shadow(12.dp, CircleShape),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = CoralButton)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "😰", fontSize = 28.sp)
                    Text(
                        text = stringResource(R.string.bb_urge_button_text),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onError,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(
            visible = showFeedback,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut()
        ) {
            Text(
                text = stringResource(R.string.urge_logged),
                style = MaterialTheme.typography.bodyMedium,
                color = TealAccent,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onNavigateToBreathe,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.bb_breathing_button),
                    style = MaterialTheme.typography.labelMedium,
                    color = Lavender,
                    maxLines = 1,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = { showScoreDialog = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.game_scores_history),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AppWalkthroughCard(
            onNavigateToCoach = onNavigateToCoach,
            onNavigateToBreathe = onNavigateToBreathe,
            onNavigateToGames = onNavigateToGames,
            onNavigateToProgress = onNavigateToProgress
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            onClick = onNavigateToPaywall,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.bb_support_app),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Unlock features & keep the app growing!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
}

@Composable
private fun LanguageDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.select_language), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val languages = listOf(
                    R.string.lang_english to "en",
                    R.string.lang_french to "fr",
                    R.string.lang_german to "de",
                    R.string.lang_spanish to "es",
                    R.string.lang_italian to "it",
                    R.string.lang_arabic to "ar",
                    R.string.lang_swahili to "sw"
                )
                languages.forEach { (nameRes, tag) ->
                    val langName = stringResource(nameRes)
                    OutlinedButton(
                        onClick = {
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(langName, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun ThemeDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.select_theme), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val themes = listOf(
                    Triple(R.string.theme_system, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, "☀️/🌙"),
                    Triple(R.string.theme_light, AppCompatDelegate.MODE_NIGHT_NO, "☀️"),
                    Triple(R.string.theme_dark, AppCompatDelegate.MODE_NIGHT_YES, "🌙")
                )
                themes.forEach { (nameRes, mode, emoji) ->
                    val themeName = stringResource(nameRes)
                    OutlinedButton(
                        onClick = {
                            com.nailbitebreaker.core.data.ThemePreferences.saveThemeMode(context, mode)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("$emoji  $themeName", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), fontWeight = FontWeight.Bold)
            }
        }
    )
}

private data class WalkthroughStep(
    val titleRes: Int,
    val subtitleRes: Int,
    val descRes: Int,
    val actionRes: Int,
    val iconEmoji: String,
    val color: Color,
    val onAction: () -> Unit
)

@Composable
private fun AppWalkthroughCard(
    onNavigateToCoach: () -> Unit,
    onNavigateToBreathe: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToProgress: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var currentStepIndex by remember { mutableStateOf(0) }

    val steps = remember(onNavigateToCoach, onNavigateToBreathe, onNavigateToGames, onNavigateToProgress) {
        listOf(
            WalkthroughStep(
                titleRes = R.string.walkthrough_step1_title,
                subtitleRes = R.string.walkthrough_step1_subtitle,
                descRes = R.string.walkthrough_step1_desc,
                actionRes = R.string.walkthrough_step1_action,
                iconEmoji = "😰",
                color = CoralButton,
                onAction = onNavigateToCoach
            ),
            WalkthroughStep(
                titleRes = R.string.walkthrough_step2_title,
                subtitleRes = R.string.walkthrough_step2_subtitle,
                descRes = R.string.walkthrough_step2_desc,
                actionRes = R.string.walkthrough_step2_action,
                iconEmoji = "🌬️",
                color = Lavender,
                onAction = onNavigateToBreathe
            ),
            WalkthroughStep(
                titleRes = R.string.walkthrough_step3_title,
                subtitleRes = R.string.walkthrough_step3_subtitle,
                descRes = R.string.walkthrough_step3_desc,
                actionRes = R.string.walkthrough_step3_action,
                iconEmoji = "🎮",
                color = TealAccent,
                onAction = onNavigateToGames
            ),
            WalkthroughStep(
                titleRes = R.string.walkthrough_step4_title,
                subtitleRes = R.string.walkthrough_step4_subtitle,
                descRes = R.string.walkthrough_step4_desc,
                actionRes = R.string.walkthrough_step4_action,
                iconEmoji = "📈",
                color = Lavender,
                onAction = onNavigateToProgress
            )
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "💡", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.walkthrough_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.walkthrough_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }

                TextButton(onClick = { isExpanded = !isExpanded }) {
                    Text(
                        text = if (isExpanded) stringResource(R.string.walkthrough_hide) else stringResource(R.string.walkthrough_show),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(16.dp))

                    val step = steps[currentStepIndex]

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.walkthrough_step_format, currentStepIndex + 1, steps.size),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = step.color
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            steps.indices.forEach { index ->
                                Box(
                                    modifier = Modifier
                                        .size(if (index == currentStepIndex) 10.dp else 8.dp)
                                        .background(
                                            color = if (index == currentStepIndex) step.color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                            shape = CircleShape
                                        )
                                        .clickable { currentStepIndex = index }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = step.color.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = step.color.copy(alpha = 0.25f),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = step.iconEmoji, fontSize = 22.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = stringResource(step.titleRes),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(step.subtitleRes),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = step.color
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = stringResource(step.descRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                lineHeight = 20.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = step.onAction,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = step.color),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text(
                                    text = stringResource(step.actionRes),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (currentStepIndex > 0) currentStepIndex-- },
                            enabled = currentStepIndex > 0,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(stringResource(R.string.walkthrough_prev))
                        }

                        Button(
                            onClick = {
                                if (currentStepIndex < steps.size - 1) {
                                    currentStepIndex++
                                } else {
                                    isExpanded = false
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (currentStepIndex < steps.size - 1)
                                    stringResource(R.string.walkthrough_next)
                                else
                                    stringResource(R.string.walkthrough_finish)
                            )
                        }
                    }
                }
            }
        }
    }
}
