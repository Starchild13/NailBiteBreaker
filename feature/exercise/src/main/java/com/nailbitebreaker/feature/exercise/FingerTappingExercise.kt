package com.nailbitebreaker.feature.exercise

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraFront
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nailbitebreaker.core.data.GameScorePreferences
import com.nailbitebreaker.feature.home.GameHistorySection
import com.nailbitebreaker.feature.home.GameScoreSummaryRow
import kotlinx.coroutines.delay
import kotlin.math.abs

data class FingerStep(
    val name: String,
    val emoji: String,
    val description: String,
    val accentColor: Color
)

data class HandExerciseSet(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val emoji: String,
    val steps: List<FingerStep>
)

val HAND_EXERCISE_SETS = listOf(
    HandExerciseSet(
        id = "shaking",
        title = "Shaking Hands",
        subtitle = "Tremor & Tension Release",
        description = "Shake hands gently to release muscle tension and break nervous energy loops.",
        emoji = "🫱",
        steps = listOf(
            FingerStep("Shake Left", "👋", "Shake hands gently left and right", Color(0xFF00BCD4)),
            FingerStep("Shake Up", "🙌", "Shake hands gently up and down", Color(0xFF2196F3)),
            FingerStep("Shake Loose", "🫱", "Shake wrists and fingers loose", Color(0xFF4CAF50)),
            FingerStep("Deep Breath", "🧘", "Hold still and take a deep breath", Color(0xFF9C27B0))
        )
    ),
    HandExerciseSet(
        id = "fist_palm",
        title = "Fist Palm Fist Palm",
        subtitle = "Alternating Tension & Release",
        description = "Alternate firmly between clenching a fist and opening your palm wide.",
        emoji = "✊",
        steps = listOf(
            FingerStep("Clench Fist", "✊", "Clench fingers into a firm fist", Color(0xFFF44336)),
            FingerStep("Open Palm", "🖐️", "Open palm and spread fingers wide", Color(0xFF4CAF50)),
            FingerStep("Clench Fist", "✊", "Clench fingers into a firm fist", Color(0xFFF44336)),
            FingerStep("Open Palm", "🖐️", "Open palm and spread fingers wide", Color(0xFF4CAF50))
        )
    ),
    HandExerciseSet(
        id = "classic",
        title = "Finger Tapping",
        subtitle = "Standard Motor Reset",
        description = "Touch thumb sequentially from index to little finger to build steady motor control.",
        emoji = "✋",
        steps = listOf(
            FingerStep("Index Tap", "☝️", "Tap thumb and index firmly", Color(0xFF4CAF50)),
            FingerStep("Middle Tap", "🖕", "Tap thumb and middle firmly", Color(0xFF2196F3)),
            FingerStep("Ring Tap", "🤟", "Tap thumb and ring firmly", Color(0xFFFF9800)),
            FingerStep("Little Tap", "🤙", "Tap thumb and little firmly", Color(0xFF9C27B0))
        )
    ),
    HandExerciseSet(
        id = "reverse",
        title = "Reverse Finger Tapping",
        subtitle = "Backward Motor Sequence",
        description = "Reverse order starting from little finger back to index for bilateral coordination.",
        emoji = "🔄",
        steps = listOf(
            FingerStep("Little Tap", "🤙", "Tap thumb and little firmly", Color(0xFF9C27B0)),
            FingerStep("Ring Tap", "🤟", "Tap thumb and ring firmly", Color(0xFFFF9800)),
            FingerStep("Middle Tap", "🖕", "Tap thumb and middle firmly", Color(0xFF2196F3)),
            FingerStep("Index Tap", "☝️", "Tap thumb and index firmly", Color(0xFF4CAF50))
        )
    ),
    HandExerciseSet(
        id = "zigzag",
        title = "Zig-Zag Precision",
        subtitle = "Cross-Finger Control",
        description = "Alternate between outer and inner fingers to heighten focus and break impulse loops.",
        emoji = "⚡",
        steps = listOf(
            FingerStep("Index Tap", "☝️", "Tap thumb and index firmly", Color(0xFF4CAF50)),
            FingerStep("Ring Tap", "🤟", "Tap thumb and ring firmly", Color(0xFFFF9800)),
            FingerStep("Middle Tap", "🖕", "Tap thumb and middle firmly", Color(0xFF2196F3)),
            FingerStep("Little Tap", "🤙", "Tap thumb and little firmly", Color(0xFF9C27B0))
        )
    ),
    HandExerciseSet(
        id = "pinch",
        title = "Pinch & Hold",
        subtitle = "Firm Pressure Routine",
        description = "Firm pressure pinch between thumb and each fingertip held steady.",
        emoji = "🤏",
        steps = listOf(
            FingerStep("Index Pinch", "🤏", "Pinch thumb and index firmly", Color(0xFF2196F3)),
            FingerStep("Middle Pinch", "🤌", "Pinch thumb and middle firmly", Color(0xFF009688)),
            FingerStep("Ring Pinch", "👌", "Pinch thumb and ring firmly", Color(0xFF8BC34A)),
            FingerStep("Little Pinch", "🤞", "Pinch thumb and little firmly", Color(0xFFFFEB3B))
        )
    ),
    HandExerciseSet(
        id = "wave",
        title = "Wave Ripple",
        subtitle = "Bilateral Fluid Motion",
        description = "Smooth wave motion flowing outwards and inwards across all fingers.",
        emoji = "🌊",
        steps = listOf(
            FingerStep("Index Tap", "☝️", "Tap thumb and index firmly", Color(0xFF4CAF50)),
            FingerStep("Middle Tap", "🖕", "Tap thumb and middle firmly", Color(0xFF2196F3)),
            FingerStep("Ring Tap", "🤟", "Tap thumb and ring firmly", Color(0xFFFF9800)),
            FingerStep("Little Tap", "🤙", "Tap thumb and little firmly", Color(0xFF9C27B0)),
            FingerStep("Ring Tap", "🤟", "Tap thumb and ring firmly", Color(0xFFFF9800)),
            FingerStep("Middle Tap", "🖕", "Tap thumb and middle firmly", Color(0xFF2196F3))
        )
    ),
    HandExerciseSet(
        id = "double_tap",
        title = "Double Tap Pulse",
        subtitle = "Rhythmic Dual Beats",
        description = "Double tap each finger sequentially to reinforce rhythm and tactile focus.",
        emoji = "🎵",
        steps = listOf(
            FingerStep("Index 1st", "☝️", "First tap index & thumb", Color(0xFF4CAF50)),
            FingerStep("Index 2nd", "☝️", "Second tap index & thumb", Color(0xFF4CAF50)),
            FingerStep("Middle 1st", "🖕", "First tap middle & thumb", Color(0xFF2196F3)),
            FingerStep("Middle 2nd", "🖕", "Second tap middle & thumb", Color(0xFF2196F3)),
            FingerStep("Ring 1st", "🤟", "First tap ring & thumb", Color(0xFFFF9800)),
            FingerStep("Ring 2nd", "🤟", "Second tap ring & thumb", Color(0xFFFF9800)),
            FingerStep("Little 1st", "🤙", "First tap little & thumb", Color(0xFF9C27B0)),
            FingerStep("Little 2nd", "🤙", "Second tap little & thumb", Color(0xFF9C27B0))
        )
    ),
    HandExerciseSet(
        id = "diamond",
        title = "Diamond Alternation",
        subtitle = "Cross-Lateral Focus",
        description = "Alternate between outer and inner fingers for advanced coordination.",
        emoji = "💎",
        steps = listOf(
            FingerStep("Index Tap", "☝️", "Tap thumb and index firmly", Color(0xFF4CAF50)),
            FingerStep("Little Tap", "🤙", "Tap thumb and little firmly", Color(0xFF9C27B0)),
            FingerStep("Middle Tap", "🖕", "Tap thumb and middle firmly", Color(0xFF2196F3)),
            FingerStep("Ring Tap", "🤟", "Tap thumb and ring firmly", Color(0xFFFF9800)),
            FingerStep("Index Tap", "☝️", "Tap thumb and index firmly", Color(0xFF4CAF50))
        )
    ),
    HandExerciseSet(
        id = "span",
        title = "Open & Close Span",
        subtitle = "Hand Relaxation & Tension Release",
        description = "Alternate between tapping fingers and spreading palm open to release tension.",
        emoji = "🖐️",
        steps = listOf(
            FingerStep("Index Tap", "☝️", "Tap thumb and index firmly", Color(0xFF4CAF50)),
            FingerStep("Palm Stretch", "🖐️", "Spread hand wide to release tension", Color(0xFF00BCD4)),
            FingerStep("Little Tap", "🤙", "Tap thumb and little firmly", Color(0xFF9C27B0)),
            FingerStep("Palm Stretch", "🖐️", "Spread hand wide to release tension", Color(0xFF00BCD4))
        )
    )
)

@Composable
fun FingerTappingExercise(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var stats by remember {
        mutableStateOf(GameScorePreferences.getGameStats(context, GameScorePreferences.GAME_FINGER_TAPPING))
    }

    var selectedSetIndex by remember { mutableIntStateOf(0) }
    val currentExerciseSet = HAND_EXERCISE_SETS[selectedSetIndex]

    var isSelectingSet by remember { mutableStateOf(false) }
    var currentStepIndex by remember { mutableIntStateOf(0) }
    var totalTouchesCompleted by remember { mutableIntStateOf(0) }
    var roundsCompleted by remember { mutableIntStateOf(0) }
    var isExercising by remember { mutableStateOf(true) }
    var feedbackMessage by remember { mutableStateOf("Position hand in front of camera! Auto-advances every 5s 📸") }

    var elapsedTimeSeconds by remember { mutableLongStateOf(0L) }
    var stepTimerSeconds by remember { mutableIntStateOf(0) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf("") }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCameraPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    // Sensor listener for Shaking Hands exercise
    DisposableEffect(currentExerciseSet.id, isExercising) {
        var sensorEventListener: SensorEventListener? = null
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (currentExerciseSet.id == "shaking" && accelerometer != null) {
            var lastShakeTime = 0L
            sensorEventListener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    if (event == null || !isExercising || isSelectingSet) return
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]

                    val acceleration = Math.sqrt((x * x + y * y + z * z).toDouble()).toFloat() - 9.81f

                    if (Math.abs(acceleration) > 3.2f) {
                        val now = System.currentTimeMillis()
                        if (now - lastShakeTime > 900L) {
                            lastShakeTime = now
                            stepTimerSeconds = 0
                            totalTouchesCompleted++
                            if (currentStepIndex == currentExerciseSet.steps.size - 1) {
                                roundsCompleted++
                                currentStepIndex = 0
                                feedbackMessage = "🫱 [Sensor Shake] Great job shaking! Round $roundsCompleted 🎉"
                                stats = GameScorePreferences.recordScore(context, GameScorePreferences.GAME_FINGER_TAPPING, roundsCompleted)
                            } else {
                                currentStepIndex++
                                val nextStep = currentExerciseSet.steps[currentStepIndex]
                                feedbackMessage = "🫱 [Sensor Shake] Next: ${nextStep.emoji} ${nextStep.name}"
                            }
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sensorManager.registerListener(sensorEventListener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            if (sensorEventListener != null && sensorManager != null) {
                sensorManager.unregisterListener(sensorEventListener)
            }
        }
    }

    LaunchedEffect(isExercising) {
        if (isExercising) {
            while (isExercising) {
                delay(1000L)
                elapsedTimeSeconds++
            }
        }
    }

    fun advanceFinger(detectedByCamera: Boolean = false) {
        stepTimerSeconds = 0
        totalTouchesCompleted++
        val sourceLabel = if (detectedByCamera) "📸 [Camera Motion] " else "⏱️ [Auto 5s] "
        if (currentStepIndex == currentExerciseSet.steps.size - 1) {
            roundsCompleted++
            currentStepIndex = 0
            feedbackMessage = "${sourceLabel}Great job! Completed ${currentExerciseSet.title} (Round $roundsCompleted) 🎉"
            stats = GameScorePreferences.recordScore(context, GameScorePreferences.GAME_FINGER_TAPPING, roundsCompleted)
        } else {
            currentStepIndex++
            val nextStep = currentExerciseSet.steps[currentStepIndex]
            feedbackMessage = "${sourceLabel}Next: ${nextStep.emoji} ${nextStep.name} (Auto in ${5 - stepTimerSeconds}s)"
        }
    }

    LaunchedEffect(isExercising, isSelectingSet, currentStepIndex) {
        if (isExercising && !isSelectingSet) {
            stepTimerSeconds = 0
            while (isExercising && !isSelectingSet) {
                delay(1000L)
                stepTimerSeconds++
                if (stepTimerSeconds >= 5) {
                    stepTimerSeconds = 0
                    advanceFinger(detectedByCamera = false)
                }
            }
        }
    }

    fun restartExercise() {
        currentStepIndex = 0
        totalTouchesCompleted = 0
        roundsCompleted = 0
        elapsedTimeSeconds = 0L
        stepTimerSeconds = 0
        isExercising = true
        feedbackMessage = if (currentExerciseSet.id == "shaking") "🫱 Shake your hands/device gently to advance steps!" else "Position hand in front of camera! Auto-advances every 5s 📸"
        stats = GameScorePreferences.getGameStats(context, GameScorePreferences.GAME_FINGER_TAPPING)
    }

    fun selectSet(index: Int) {
        selectedSetIndex = index
        currentStepIndex = 0
        totalTouchesCompleted = 0
        roundsCompleted = 0
        stepTimerSeconds = 0
        isSelectingSet = false
        val set = HAND_EXERCISE_SETS[index]
        feedbackMessage = if (set.id == "shaking") "🫱 Shake your hands/device gently to advance steps!" else "Started ${set.title}. Ready!"
    }

    val currentStep = currentExerciseSet.steps.getOrElse(currentStepIndex) { currentExerciseSet.steps[0] }

    val pulse = rememberInfiniteTransition(label = "target_pulse")
    val targetScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "target_scale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.finger_tapping_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = currentExerciseSet.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { isSelectingSet = !isSelectingSet }) {
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = stringResource(R.string.finger_switch_set),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "${elapsedTimeSeconds}s",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isSelectingSet) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.choose_hand_exercise_set),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HAND_EXERCISE_SETS.forEachIndexed { index, exerciseSet ->
                        val isSelected = index == selectedSetIndex
                        val cardBg = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface

                        Card(
                            onClick = { selectSet(index) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = exerciseSet.emoji, fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exerciseSet.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = exerciseSet.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = stringResource(R.string.finger_selected),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { isSelectingSet = false },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.finger_start_exercise))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatBox(
                label = stringResource(R.string.completed_rounds),
                value = "$roundsCompleted",
                modifier = Modifier.weight(1f)
            )
            StatBox(
                label = stringResource(R.string.total_taps),
                value = "$totalTouchesCompleted",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(2.dp, currentStep.accentColor, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                if (cameraError.isNotEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraFront,
                            contentDescription = stringResource(R.string.finger_camera_error),
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = cameraError,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.camera_sim_mode),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }.also { previewView ->
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    try {
                                        val cameraProvider = cameraProviderFuture.get()
                                        val preview = Preview.Builder().build().also { p ->
                                            p.surfaceProvider = previewView.surfaceProvider
                                        }

                                        var lastTouchTime = 0L
                                        var lastAvgLuma = -1.0
                                        val imageAnalysis = ImageAnalysis.Builder()
                                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                            .build()
                                            .also { analysis ->
                                                analysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy: ImageProxy ->
                                                    try {
                                                        val buffer = imageProxy.planes[0].buffer
                                                        val bytes = ByteArray(buffer.remaining())
                                                        buffer.get(bytes)
                                                        var sum = 0L
                                                        val step = maxOf(1, bytes.size / 64)
                                                        var count = 0
                                                        for (i in bytes.indices step step) {
                                                            sum += (bytes[i].toInt() and 0xFF)
                                                            count++
                                                        }
                                                        val avgLuma = if (count > 0) sum.toDouble() / count else 0.0

                                                        if (lastAvgLuma >= 0.0) {
                                                            val diff = abs(avgLuma - lastAvgLuma)
                                                            val now = System.currentTimeMillis()
                                                            if (diff > 14.0 && (now - lastTouchTime > 1500L)) {
                                                                lastTouchTime = now
                                                                advanceFinger(detectedByCamera = true)
                                                            }
                                                        }
                                                        lastAvgLuma = avgLuma
                                                    } catch (_: Exception) {
                                                    } finally {
                                                        imageProxy.close()
                                                    }
                                                }
                                            }

                                        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            cameraSelector,
                                            preview,
                                            imageAnalysis
                                        )
                                    } catch (e: Exception) {
                                        cameraError = "Unable to start camera: ${e.localizedMessage ?: "Unknown error"}"
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraFront,
                        contentDescription = stringResource(R.string.finger_camera_required),
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.camera_required_title),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.camera_required_desc),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { launcher.launch(Manifest.permission.CAMERA) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.finger_enable_camera))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = currentStep.emoji, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AUTO NEXT IN ${5 - stepTimerSeconds}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentStep.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = currentStep.accentColor
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = feedbackMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Exercise Guidance Cards (${currentExerciseSet.title}):",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            currentExerciseSet.steps.forEachIndexed { index, step ->
                val isCurrentTarget = index == currentStepIndex
                val backgroundColor by animateColorAsState(
                    if (isCurrentTarget) step.accentColor else MaterialTheme.colorScheme.surfaceVariant,
                    label = "step_bg"
                )

                Surface(
                    onClick = {
                        if (isCurrentTarget) {
                            advanceFinger(detectedByCamera = false)
                        } else {
                            currentStepIndex = index
                            stepTimerSeconds = 0
                            feedbackMessage = "Selected step: ${step.name} - ${step.description}"
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .scale(if (isCurrentTarget) targetScale else 1f),
                    shape = RoundedCornerShape(16.dp),
                    color = backgroundColor
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = step.emoji, fontSize = 26.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = step.name.split(" ")[0],
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = if (isCurrentTarget) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { advanceFinger(detectedByCamera = false) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.next_step_manual_tap),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = { restartExercise() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.finger_restart_set))
        }

        Spacer(modifier = Modifier.height(20.dp))

        GameScoreSummaryRow(stats = stats, scoreUnit = "Rnds")
        Spacer(modifier = Modifier.height(12.dp))
        GameHistorySection(history = stats.history, scoreUnit = "Rnds", maxDisplay = 3)
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}
