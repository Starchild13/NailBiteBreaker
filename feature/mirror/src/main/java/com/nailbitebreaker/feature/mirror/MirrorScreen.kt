package com.nailbitebreaker.feature.mirror

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview as CameraPreview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraFront
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nailbitebreaker.core.data.MirrorClipPreferences
import com.nailbitebreaker.core.model.AppWindowSizeClass
import com.nailbitebreaker.core.model.rememberAppWindowSizeClass
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

data class Affirmation(
    val text: String,
    val category: String
)

private val AFFIRMATIONS = listOf(
    Affirmation("I am calm, in control, and proud of myself.", "Mindfulness"),
    Affirmation("My hands are strong, healthy, and healing every day.", "Healing"),
    Affirmation("Every moment is a fresh start to make a positive choice.", "Control"),
    Affirmation("I choose peace and patience over the urge.", "Mindfulness"),
    Affirmation("I respect, nurture, and care for my body.", "Self-Love"),
    Affirmation("I am building a stronger, healthier version of me every single day.", "Growth"),
    Affirmation("I am resilient, and this passing urge does not control me.", "Urge Control"),
    Affirmation("I am worthy of love, care, and inner peace.", "Self-Love"),
    Affirmation("My progress is powerful, one mindful breath at a time.", "Mindfulness"),
    Affirmation("I release stress without needing to bite my nails.", "Relief"),
    Affirmation("My hands reflect my self-care and inner calmness.", "Healing"),
    Affirmation("I am patient with my journey and proud of how far I've come.", "Growth")
)

enum class MirrorGlowMode(val label: String, val color: Color, val secondaryColor: Color) {
    LAVENDER("Calm Lavender", Color(0xFFB39DDB), Color(0xFF7E57C2)),
    GOLD("Warm Gold", Color(0xFFFFD54F), Color(0xFFFFB300)),
    ROSE("Rose Quartz", Color(0xFFF48FB1), Color(0xFFEC407A)),
    CYAN("Crystal Cyan", Color(0xFF80DEEA), Color(0xFF00ACC1)),
    VANITY_WHITE("Studio White", Color(0xFFFFFFFF), Color(0xFFE0E0E0))
}

@Composable
fun MirrorScreen(
    onBack: () -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isInPreview = LocalInspectionMode.current
    val windowSizeClass = rememberAppWindowSizeClass()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    var hasCameraPermission by remember {
        mutableStateOf(
            isInPreview || ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            isInPreview || ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    var isLiveCameraEnabled by remember { mutableStateOf(!isInPreview && hasCameraPermission) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    var isRecording by remember { mutableStateOf(false) }
    var recordingTimerSeconds by remember { mutableIntStateOf(0) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }
    var videoCaptureInstance by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }

    var savedClips by remember { mutableStateOf(MirrorClipPreferences.getSavedClips(context)) }
    var showSavedClipsDialog by remember { mutableStateOf(false) }
    var selectedClipToRewatch by remember { mutableStateOf<MirrorClipPreferences.MirrorClip?>(null) }
    var recordSuccessMessage by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val camGranted = permissions[Manifest.permission.CAMERA] ?: hasCameraPermission
        val micGranted = permissions[Manifest.permission.RECORD_AUDIO] ?: hasAudioPermission
        hasCameraPermission = camGranted
        hasAudioPermission = micGranted
        if (camGranted) {
            isLiveCameraEnabled = true
        }
    }

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showOnlyFavorites by remember { mutableStateOf(false) }
    var currentAffirmationIndex by remember { mutableIntStateOf(0) }
    var isAutoPlaying by remember { mutableStateOf(true) }
    var glowMode by remember { mutableStateOf(MirrorGlowMode.LAVENDER) }
    var showColorPicker by remember { mutableStateOf(false) }
    val showVanityLights = true
    var favorites by remember { mutableStateOf(setOf<Int>()) }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isTtsSpeaking by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        var ttsEngine: TextToSpeech? = null
        if (!isInPreview) {
            try {
                ttsEngine = TextToSpeech(context) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        ttsEngine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                isTtsSpeaking = true
                            }
                            override fun onDone(utteranceId: String?) {
                                isTtsSpeaking = false
                            }
                            override fun onError(utteranceId: String?) {
                                isTtsSpeaking = false
                            }
                        })
                    }
                }
            } catch (e: Exception) {
                ttsEngine = null
            }
        }
        tts = ttsEngine
        onDispose {
            try {
                ttsEngine?.stop()
                ttsEngine?.shutdown()
            } catch (e: Exception) {}
        }
    }

    // Filter affirmations based on user selection
    val filteredAffirmationIndices = remember(selectedCategory, showOnlyFavorites, favorites) {
        AFFIRMATIONS.indices.filter { index ->
            val matchesCategory = selectedCategory == null || AFFIRMATIONS[index].category.equals(selectedCategory, ignoreCase = true)
            val matchesFavorites = !showOnlyFavorites || favorites.contains(index)
            matchesCategory && matchesFavorites
        }
    }

    // Ensure index remains valid within current filtered list
    val validCurrentIndex = if (filteredAffirmationIndices.isNotEmpty()) {
        if (currentAffirmationIndex in filteredAffirmationIndices) currentAffirmationIndex else filteredAffirmationIndices.first()
    } else 0

    val currentAffirmationIndexInFiltered = filteredAffirmationIndices.indexOf(validCurrentIndex).let { if (it >= 0) it else 0 }

    LaunchedEffect(isAutoPlaying, validCurrentIndex, isRecording, filteredAffirmationIndices) {
        if (isAutoPlaying && !isRecording && filteredAffirmationIndices.isNotEmpty()) {
            delay(7.seconds)
            val nextPos = (currentAffirmationIndexInFiltered + 1) % filteredAffirmationIndices.size
            currentAffirmationIndex = filteredAffirmationIndices[nextPos]
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingTimerSeconds = 0
            while (isRecording) {
                delay(1000L)
                recordingTimerSeconds++
            }
        }
    }

    val currentAffirmation = if (filteredAffirmationIndices.isNotEmpty()) {
        AFFIRMATIONS[validCurrentIndex]
    } else {
        Affirmation("No affirmations match your filter.", "Favorites")
    }
    val isFavorite = favorites.contains(validCurrentIndex)

    @Suppress("MissingPermission")
    fun startVideoRecording() {
        if (!hasCameraPermission || !hasAudioPermission) {
            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
            return
        }
        val vc = videoCaptureInstance
        if (vc == null) {
            cameraError = "Camera not ready for recording."
            return
        }

        val name = "Affirmation_${System.currentTimeMillis()}.mp4"
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/NailBiteBreaker")
        }

        val mediaStoreOutputOptions = MediaStoreOutputOptions.Builder(
            context.contentResolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        ).setContentValues(contentValues).build()

        try {
            val recording = vc.output
                .prepareRecording(context, mediaStoreOutputOptions)
                .withAudioEnabled()
                .start(ContextCompat.getMainExecutor(context)) { recordEvent ->
                    when (recordEvent) {
                        is VideoRecordEvent.Start -> {
                            isRecording = true
                        }
                        is VideoRecordEvent.Finalize -> {
                            isRecording = false
                            if (!recordEvent.hasError()) {
                                val savedUri = recordEvent.outputResults.outputUri.toString()
                                savedClips = MirrorClipPreferences.saveClip(context, savedUri, currentAffirmation.text)
                                recordSuccessMessage = "Affirmation clip saved successfully! ✨"
                            } else {
                                activeRecording?.close()
                                activeRecording = null
                                cameraError = "Recording error: ${recordEvent.error}"
                            }
                        }
                    }
                }
            activeRecording = recording
        } catch (e: Exception) {
            cameraError = "Failed to start recording: ${e.localizedMessage}"
            isRecording = false
        }
    }

    fun stopVideoRecording() {
        activeRecording?.stop()
        activeRecording?.close()
        activeRecording = null
        isRecording = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0B14))
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "mirror_pulse")
        val pulseAlpha by infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = if (isRecording) 0.8f else 0.55f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (isRecording) 1000 else 3000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )

        val shimmerOffset by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1000f,
            animationSpec = infiniteRepeatable(
                animation = tween(6000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_offset"
        )

        val activeGlowColor = if (isRecording) Color(0xFFFF4081) else glowMode.color
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        activeGlowColor.copy(alpha = pulseAlpha),
                        activeGlowColor.copy(alpha = pulseAlpha * 0.4f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2, size.height * 0.35f),
                    radius = size.width * 0.85f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MirrorHeader(
                onBack = onBack,
                isLiveCameraEnabled = isLiveCameraEnabled,
                glowMode = glowMode
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Category & Favorites filter chips bar
            CategoryFilterRow(
                categories = listOf("Mindfulness", "Healing", "Control", "Self-Love", "Growth", "Urge Control", "Relief"),
                selectedCategory = selectedCategory,
                onSelectCategory = { cat ->
                    selectedCategory = if (selectedCategory == cat) null else cat
                },
                showOnlyFavorites = showOnlyFavorites,
                favoritesCount = favorites.size,
                onToggleShowFavorites = { showOnlyFavorites = !showOnlyFavorites },
                glowColor = glowMode.color
            )

            Spacer(modifier = Modifier.height(6.dp))

            val toggleCameraLambda = {
                if (!hasCameraPermission || !hasAudioPermission) {
                    permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                } else {
                    isLiveCameraEnabled = !isLiveCameraEnabled
                }
            }

            if (isLandscape || windowSizeClass == AppWindowSizeClass.Expanded || windowSizeClass == AppWindowSizeClass.Large) {
                // Wide / Landscape Layout: Side by Side
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(0.45f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        MirrorGlassFrame(
                            glowMode = glowMode,
                            showVanityLights = showVanityLights,
                            shimmerOffset = shimmerOffset,
                            isLiveCameraEnabled = isLiveCameraEnabled && hasCameraPermission && cameraError == null,
                            lifecycleOwner = lifecycleOwner,
                            onCameraError = { err -> cameraError = err },
                            onRequestPermission = {
                                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                            },
                            isInPreview = isInPreview,
                            isRecording = isRecording,
                            recordingTimerSeconds = recordingTimerSeconds,
                            onVideoCaptureCreated = { vc -> videoCaptureInstance = vc }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(0.55f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        AffirmationControlPanel(
                            affirmation = currentAffirmation,
                            currentIndex = currentAffirmationIndexInFiltered,
                            totalCount = filteredAffirmationIndices.size,
                            isFavorite = isFavorite,
                            isAutoPlaying = isAutoPlaying,
                            isTtsSpeaking = isTtsSpeaking,
                            isRecording = isRecording,
                            glowColor = glowMode.color,
                            glowMode = glowMode,
                            isLiveCameraEnabled = isLiveCameraEnabled,
                            savedClipsCount = savedClips.size,
                            isEmptyState = filteredAffirmationIndices.isEmpty(),
                            onNext = {
                                if (filteredAffirmationIndices.isNotEmpty()) {
                                    val nextPos = (currentAffirmationIndexInFiltered + 1) % filteredAffirmationIndices.size
                                    currentAffirmationIndex = filteredAffirmationIndices[nextPos]
                                }
                            },
                            onPrev = {
                                if (filteredAffirmationIndices.isNotEmpty()) {
                                    val prevPos = if (currentAffirmationIndexInFiltered > 0) currentAffirmationIndexInFiltered - 1 else filteredAffirmationIndices.size - 1
                                    currentAffirmationIndex = filteredAffirmationIndices[prevPos]
                                }
                            },
                            onToggleAutoPlay = { isAutoPlaying = !isAutoPlaying },
                            onToggleFavorite = {
                                if (filteredAffirmationIndices.isNotEmpty()) {
                                    favorites = if (isFavorite) favorites - validCurrentIndex else favorites + validCurrentIndex
                                }
                            },
                            onSpeak = {
                                tts?.let { engine ->
                                    try {
                                        engine.language = Locale.getDefault()
                                        engine.speak(currentAffirmation.text, TextToSpeech.QUEUE_FLUSH, null, "affirmation_tts")
                                        isTtsSpeaking = true
                                    } catch (e: Exception) {}
                                }
                            },
                            onShuffle = {
                                if (filteredAffirmationIndices.isNotEmpty()) {
                                    val remaining = filteredAffirmationIndices.filter { it != validCurrentIndex }
                                    if (remaining.isNotEmpty()) {
                                        currentAffirmationIndex = remaining.random()
                                    }
                                }
                            },
                            onResetFilters = {
                                selectedCategory = null
                                showOnlyFavorites = false
                            },
                            onStartRecording = { startVideoRecording() },
                            onStopRecording = { stopVideoRecording() },
                            onToggleCamera = toggleCameraLambda,
                            onToggleGlowPicker = { showColorPicker = !showColorPicker },
                            onOpenSavedClips = { showSavedClipsDialog = true }
                        )
                    }
                }
            } else {
                // Portrait Layout with vertical scrolling fallback if height is constrained
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        MirrorGlassFrame(
                            glowMode = glowMode,
                            showVanityLights = showVanityLights,
                            shimmerOffset = shimmerOffset,
                            isLiveCameraEnabled = isLiveCameraEnabled && hasCameraPermission && cameraError == null,
                            lifecycleOwner = lifecycleOwner,
                            onCameraError = { err -> cameraError = err },
                            onRequestPermission = {
                                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                            },
                            isInPreview = isInPreview,
                            isRecording = isRecording,
                            recordingTimerSeconds = recordingTimerSeconds,
                            onVideoCaptureCreated = { vc -> videoCaptureInstance = vc }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    AffirmationControlPanel(
                        affirmation = currentAffirmation,
                        currentIndex = currentAffirmationIndexInFiltered,
                        totalCount = filteredAffirmationIndices.size,
                        isFavorite = isFavorite,
                        isAutoPlaying = isAutoPlaying,
                        isTtsSpeaking = isTtsSpeaking,
                        isRecording = isRecording,
                        glowColor = glowMode.color,
                        glowMode = glowMode,
                        isLiveCameraEnabled = isLiveCameraEnabled,
                        savedClipsCount = savedClips.size,
                        isEmptyState = filteredAffirmationIndices.isEmpty(),
                        onNext = {
                            if (filteredAffirmationIndices.isNotEmpty()) {
                                val nextPos = (currentAffirmationIndexInFiltered + 1) % filteredAffirmationIndices.size
                                currentAffirmationIndex = filteredAffirmationIndices[nextPos]
                            }
                        },
                        onPrev = {
                            if (filteredAffirmationIndices.isNotEmpty()) {
                                val prevPos = if (currentAffirmationIndexInFiltered > 0) currentAffirmationIndexInFiltered - 1 else filteredAffirmationIndices.size - 1
                                currentAffirmationIndex = filteredAffirmationIndices[prevPos]
                            }
                        },
                        onToggleAutoPlay = { isAutoPlaying = !isAutoPlaying },
                        onToggleFavorite = {
                            if (filteredAffirmationIndices.isNotEmpty()) {
                                favorites = if (isFavorite) favorites - validCurrentIndex else favorites + validCurrentIndex
                            }
                        },
                        onSpeak = {
                            tts?.let { engine ->
                                try {
                                    engine.language = Locale.getDefault()
                                    engine.speak(currentAffirmation.text, TextToSpeech.QUEUE_FLUSH, null, "affirmation_tts")
                                    isTtsSpeaking = true
                                } catch (e: Exception) {}
                            }
                        },
                        onShuffle = {
                            if (filteredAffirmationIndices.isNotEmpty()) {
                                val remaining = filteredAffirmationIndices.filter { it != validCurrentIndex }
                                if (remaining.isNotEmpty()) {
                                    currentAffirmationIndex = remaining.random()
                                }
                            }
                        },
                        onResetFilters = {
                            selectedCategory = null
                            showOnlyFavorites = false
                        },
                        onStartRecording = { startVideoRecording() },
                        onStopRecording = { stopVideoRecording() },
                        onToggleCamera = toggleCameraLambda,
                        onToggleGlowPicker = { showColorPicker = !showColorPicker },
                        onOpenSavedClips = { showSavedClipsDialog = true }
                    )
                }
            }
        }

        if (showColorPicker) {
            GlowThemePickerDialog(
                glowMode = glowMode,
                onSelectGlowMode = { mode ->
                    glowMode = mode
                    showColorPicker = false
                },
                onDismiss = { showColorPicker = false }
            )
        }

        if (showSavedClipsDialog) {
            SavedClipsDialog(
                clips = savedClips,
                onDismiss = { showSavedClipsDialog = false },
                onSelectClip = { clip -> selectedClipToRewatch = clip },
                onDeleteClip = { id ->
                    savedClips = MirrorClipPreferences.deleteClip(context, id)
                }
            )
        }

        selectedClipToRewatch?.let { clip ->
            VideoRewatchDialog(
                clip = clip,
                onDismiss = { selectedClipToRewatch = null }
            )
        }

        recordSuccessMessage?.let { msg ->
            LaunchedEffect(msg) {
                delay(3000L)
                recordSuccessMessage = null
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 72.dp)
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1E192C),
                border = BorderStroke(1.dp, Color(0xFF4CAF50)),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun MirrorHeader(
    onBack: () -> Unit,
    isLiveCameraEnabled: Boolean,
    glowMode: MirrorGlowMode
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(44.dp)
                .background(Color.White.copy(alpha = 0.12f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = Color.White
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = glowMode.color,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.mirror_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (isLiveCameraEnabled) stringResource(R.string.mirror_subtitle_active) else stringResource(R.string.mirror_subtitle_simulated),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CategoryFilterRow(
    categories: List<String>,
    selectedCategory: String?,
    onSelectCategory: (String) -> Unit,
    showOnlyFavorites: Boolean,
    favoritesCount: Int,
    onToggleShowFavorites: () -> Unit,
    glowColor: Color
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            FilterChip(
                selected = showOnlyFavorites,
                onClick = onToggleShowFavorites,
                leadingIcon = {
                    Icon(
                        imageVector = if (showOnlyFavorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = if (showOnlyFavorites) Color(0xFFFF4081) else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = if (favoritesCount > 0) "Favorites ($favoritesCount)" else "Favorites",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = if (showOnlyFavorites) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFFF4081).copy(alpha = 0.35f),
                    containerColor = Color.White.copy(alpha = 0.08f)
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = showOnlyFavorites,
                    borderColor = Color.White.copy(alpha = 0.2f),
                    selectedBorderColor = Color(0xFFFF4081)
                )
            )
        }

        item {
            FilterChip(
                selected = selectedCategory == null && !showOnlyFavorites,
                onClick = {
                    if (showOnlyFavorites) onToggleShowFavorites()
                    if (selectedCategory != null) onSelectCategory("")
                },
                label = {
                    Text(
                        text = "All",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = if (selectedCategory == null && !showOnlyFavorites) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = glowColor.copy(alpha = 0.35f),
                    containerColor = Color.White.copy(alpha = 0.08f)
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedCategory == null && !showOnlyFavorites,
                    borderColor = Color.White.copy(alpha = 0.2f),
                    selectedBorderColor = glowColor
                )
            )
        }

        items(categories) { category ->
            val isSelected = selectedCategory.equals(category, ignoreCase = true) && !showOnlyFavorites
            FilterChip(
                selected = isSelected,
                onClick = { onSelectCategory(category) },
                label = {
                    Text(
                        text = category,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = glowColor.copy(alpha = 0.35f),
                    containerColor = Color.White.copy(alpha = 0.08f)
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = Color.White.copy(alpha = 0.2f),
                    selectedBorderColor = glowColor
                )
            )
        }
    }
}

@Composable
private fun GlowThemePickerDialog(
    glowMode: MirrorGlowMode,
    onSelectGlowMode: (MirrorGlowMode) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1E192C),
            border = BorderStroke(1.5.dp, glowMode.color.copy(alpha = 0.5f)),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LightMode,
                            contentDescription = null,
                            tint = glowMode.color,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Vanity Lighting Theme",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Text("✕", color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MirrorGlowMode.entries.forEach { mode ->
                        val isSelected = mode == glowMode
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectGlowMode(mode) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) mode.color.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(
                                1.5.dp,
                                if (isSelected) mode.color else Color.White.copy(alpha = 0.12f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(mode.color, CircleShape)
                                            .border(1.5.dp, mode.secondaryColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = Color.White
                                    )
                                }
                                if (isSelected) {
                                    Text(
                                        text = "Active ✨",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = mode.color
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MirrorGlassFrame(
    glowMode: MirrorGlowMode,
    showVanityLights: Boolean,
    shimmerOffset: Float,
    isLiveCameraEnabled: Boolean,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    onCameraError: (String) -> Unit,
    onRequestPermission: () -> Unit,
    isInPreview: Boolean,
    isRecording: Boolean,
    recordingTimerSeconds: Int,
    onVideoCaptureCreated: (VideoCapture<Recorder>) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(32.dp),
                ambientColor = if (isRecording) Color(0xFFFF4081) else glowMode.color,
                spotColor = if (isRecording) Color(0xFFFF4081) else glowMode.color
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2A2438),
                        Color(0xFF14101F)
                    )
                ),
                shape = RoundedCornerShape(32.dp)
            )
            .border(
                border = BorderStroke(
                    width = if (isRecording) 4.5.dp else 3.5.dp,
                    brush = Brush.linearGradient(
                        colors = if (isRecording) {
                            listOf(Color(0xFFFF4081), Color.White, Color(0xFFFF4081), Color.White)
                        } else {
                            listOf(
                                glowMode.color,
                                Color.White.copy(alpha = 0.9f),
                                glowMode.secondaryColor,
                                Color.White.copy(alpha = 0.5f)
                            )
                        }
                    )
                ),
                shape = RoundedCornerShape(32.dp)
            )
            .clip(RoundedCornerShape(30.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (isLiveCameraEnabled && !isInPreview) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }.also { previewView ->
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener(
                            {
                                try {
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = CameraPreview.Builder().build().also { p ->
                                        p.surfaceProvider = previewView.surfaceProvider
                                    }

                                    val recorder = Recorder.Builder()
                                        .setQualitySelector(
                                            QualitySelector.from(
                                                Quality.HD,
                                                FallbackStrategy.higherQualityOrLowerThan(Quality.HD)
                                            )
                                        )
                                        .build()
                                    val videoCapture = VideoCapture.Builder(recorder).build()
                                    onVideoCaptureCreated(videoCapture)

                                    val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        cameraSelector,
                                        preview,
                                        videoCapture
                                    )
                                } catch (e: Exception) {
                                    onCameraError("Unable to initialize camera & recorder: ${e.localizedMessage ?: "Unknown error"}")
                                }
                            },
                            ContextCompat.getMainExecutor(ctx)
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = -1f }
            )
        } else {
            SimulatedMirrorSurface(
                glowMode = glowMode,
                onRequestPermission = onRequestPermission
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val startX = (shimmerOffset % (size.width * 2)) - size.width
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.04f),
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    start = Offset(startX, 0f),
                    end = Offset(startX + (size.width * 0.5f), size.height)
                )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.55f)
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .background(
                    if (isRecording) Color(0xFFFF4081).copy(alpha = 0.9f) else Color.White.copy(alpha = 0.15f),
                    RoundedCornerShape(12.dp)
                )
                .border(
                    1.dp,
                    if (isRecording) Color.White else Color.White.copy(alpha = 0.3f),
                    RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(if (isRecording) Color.White else (if (isLiveCameraEnabled) Color(0xFF4CAF50) else glowMode.color), CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                val minutes = recordingTimerSeconds / 60
                val seconds = recordingTimerSeconds % 60
                val timeString = String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds)
                Text(
                    text = if (isRecording) "REC  $timeString" else (if (isLiveCameraEnabled) "MIRROR LIVE" else "MIRROR GLASS"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
            }
        }

        if (showVanityLights) {
            VanityLightsPerimeter(glowColor = if (isRecording) Color(0xFFFF4081) else glowMode.color)
        }
    }
}

@Composable
private fun SimulatedMirrorSurface(
    glowMode: MirrorGlowMode,
    onRequestPermission: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF332A4A),
                        Color(0xFF1B162A),
                        Color(0xFF0F0C18)
                    ),
                    radius = 900f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowMode.color.copy(alpha = 0.25f),
                        Color.Transparent
                    )
                ),
                center = Offset(size.width / 2, size.height * 0.45f),
                radius = size.width * 0.45f
            )
        }

        Surface(
            onClick = onRequestPermission,
            shape = RoundedCornerShape(20.dp),
            color = Color.Black.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, glowMode.color.copy(alpha = 0.4f)),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(glowMode.color.copy(alpha = 0.25f), CircleShape)
                        .border(1.dp, glowMode.color, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraFront,
                        contentDescription = "Enable Camera Mirror",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = stringResource(R.string.mirror_reflect_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.mirror_turn_on_camera),
                        style = MaterialTheme.typography.labelSmall,
                        color = glowMode.color,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun VanityLightsPerimeter(glowColor: Color) {
    Box(modifier = Modifier.fillMaxSize()) {
        val dotSize = 9.dp
        val dotBorder = 1.5.dp
        val dotColor = Color.White

        @Composable
        fun VanityDot(modifier: Modifier) {
            Box(
                modifier = modifier
                    .size(dotSize)
                    .shadow(6.dp, CircleShape, spotColor = glowColor, ambientColor = glowColor)
                    .background(dotColor, CircleShape)
                    .border(dotBorder, glowColor, CircleShape)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, start = 36.dp, end = 36.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            VanityDot(Modifier)
            VanityDot(Modifier)
            VanityDot(Modifier)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp, start = 36.dp, end = 36.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            VanityDot(Modifier)
            VanityDot(Modifier)
            VanityDot(Modifier)
        }
    }
}

@Composable
private fun AffirmationControlPanel(
    affirmation: Affirmation,
    currentIndex: Int,
    totalCount: Int,
    isFavorite: Boolean,
    isAutoPlaying: Boolean,
    isTtsSpeaking: Boolean,
    isRecording: Boolean,
    glowColor: Color,
    glowMode: MirrorGlowMode,
    isLiveCameraEnabled: Boolean,
    savedClipsCount: Int,
    isEmptyState: Boolean = false,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onToggleAutoPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSpeak: () -> Unit,
    onShuffle: () -> Unit,
    onResetFilters: () -> Unit = {},
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onToggleCamera: () -> Unit,
    onToggleGlowPicker: () -> Unit,
    onOpenSavedClips: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isEmptyState) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF161224).copy(alpha = 0.85f)
                ),
                border = BorderStroke(1.5.dp, glowColor.copy(alpha = 0.4f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No Affirmations Found",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try clearing your category or favorites filter to view all affirmations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onResetFilters,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, glowColor)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = glowColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.mirror_reset_filters), color = glowColor, fontSize = 13.sp)
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF161224).copy(alpha = 0.85f)
                ),
                border = BorderStroke(1.5.dp, if (isRecording) Color(0xFFFF4081) else glowColor.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Bar: Category Tag, Counter, Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = glowColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, glowColor.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = affirmation.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = glowColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                letterSpacing = 0.8.sp
                            )
                        }

                        Text(
                            text = "${currentIndex + 1} of $totalCount",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.7f)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onSpeak,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Read Affirmation Aloud",
                                    tint = if (isTtsSpeaking) glowColor else Color.White.copy(alpha = 0.75f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite Affirmation",
                                    tint = if (isFavorite) Color(0xFFFF4081) else Color.White.copy(alpha = 0.75f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Animated Affirmation Text
                    AnimatedContent(
                        targetState = affirmation.text,
                        transitionSpec = {
                            (fadeIn() + slideInVertically { it / 3 }) togetherWith (fadeOut() + slideOutVertically { -it / 3 })
                        },
                        label = "affirmation_text_anim"
                    ) { text ->
                        Text(
                            text = "“$text”",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                lineHeight = 24.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Animated Linear Progress Bar
                    val progress = if (totalCount > 0) (currentIndex + 1).toFloat() / totalCount.toFloat() else 0f
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = if (isRecording) Color(0xFFFF4081) else glowColor,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isRecording) "🔴 Recording in progress..." else (if (isAutoPlaying) "Auto-advance (7s) ON" else "Manual Navigation"),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isRecording) Color(0xFFFF4081) else Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Unified Single Control Bar: Shuffle, Previous, Record Clip, Next, Auto-Play
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onShuffle,
                enabled = !isEmptyState,
                modifier = Modifier
                    .size(42.dp)
                    .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (!isEmptyState) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onPrev,
                enabled = !isEmptyState,
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White.copy(alpha = 0.12f), CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Previous Affirmation",
                    tint = if (!isEmptyState) Color.White else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(24.dp)
                )
            }

            Button(
                onClick = {
                    if (isRecording) onStopRecording() else onStartRecording()
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRecording) Color(0xFFFF4081) else glowColor,
                    contentColor = Color(0xFF140E26)
                ),
                modifier = Modifier
                    .height(44.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(24.dp),
                        spotColor = if (isRecording) Color(0xFFFF4081) else glowColor
                    )
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Default.Pause else Icons.Default.RadioButtonChecked,
                    contentDescription = null,
                    tint = Color(0xFF140E26),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isRecording) "Stop" else "Record Clip",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            IconButton(
                onClick = onNext,
                enabled = !isEmptyState,
                modifier = Modifier
                    .size(44.dp)
                    .background(glowColor.copy(alpha = 0.3f), CircleShape)
                    .border(1.dp, glowColor, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Next Affirmation",
                    tint = if (!isEmptyState) Color.White else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(24.dp)
                )
            }

            IconButton(
                onClick = onToggleAutoPlay,
                enabled = !isEmptyState,
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        if (isAutoPlaying) glowColor.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f),
                        CircleShape
                    )
                    .border(
                        1.dp,
                        if (isAutoPlaying) glowColor else Color.White.copy(alpha = 0.2f),
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = if (isAutoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Toggle Auto Play",
                    tint = if (isAutoPlaying) glowColor else Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Tools Toolbar (Moved from top header to bottom area)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF161224).copy(alpha = 0.7f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Live Camera Toggle
                Surface(
                    onClick = onToggleCamera,
                    shape = RoundedCornerShape(12.dp),
                    color = if (isLiveCameraEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(
                        1.dp,
                        if (isLiveCameraEnabled) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.2f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isLiveCameraEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                            contentDescription = "Toggle Live Camera",
                            tint = if (isLiveCameraEnabled) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isLiveCameraEnabled) "Camera ON" else "Camera OFF",
                            color = if (isLiveCameraEnabled) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Glow Lighting Theme Picker
                Surface(
                    onClick = onToggleGlowPicker,
                    shape = RoundedCornerShape(12.dp),
                    color = glowMode.color.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, glowMode.color.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LightMode,
                            contentDescription = "Mirror Glow Lighting",
                            tint = glowMode.color,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = glowMode.label,
                            color = glowMode.color,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Saved Clips Library
                Surface(
                    onClick = onOpenSavedClips,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Default.VideoLibrary,
                                contentDescription = "Saved Clips Library",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            if (savedClipsCount > 0) {
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 6.dp, y = (-4).dp),
                                    shape = CircleShape,
                                    color = Color(0xFFFF4081)
                                ) {
                                    Text(
                                        text = "$savedClipsCount",
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Clips",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedClipsDialog(
    clips: List<MirrorClipPreferences.MirrorClip>,
    onDismiss: () -> Unit,
    onSelectClip: (MirrorClipPreferences.MirrorClip) -> Unit,
    onDeleteClip: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF1A1528),
            border = BorderStroke(1.5.dp, Color(0xFFB39DDB).copy(alpha = 0.4f)),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = null,
                            tint = Color(0xFFB39DDB),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.mirror_saved_clips_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f))
                    ) {
                        Text(stringResource(R.string.mirror_done), color = Color.White, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (clips.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.VideocamOff,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.4f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.mirror_no_clips),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.65f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.mirror_record_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.45f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(clips, key = { it.id }) { clip ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectClip(clip) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF262038)),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(Color(0xFFFF4081).copy(alpha = 0.2f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayCircle,
                                                contentDescription = "Rewatch Clip",
                                                tint = Color(0xFFFF4081),
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "“${clip.affirmationText}”",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = clip.formattedDate,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.5f)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { onDeleteClip(clip.id) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Clip",
                                            tint = Color.White.copy(alpha = 0.5f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoRewatchDialog(
    clip: MirrorClipPreferences.MirrorClip,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 480.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF14101F),
            border = BorderStroke(1.5.dp, Color(0xFFFF4081).copy(alpha = 0.5f)),
            shadowElevation = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.mirror_rewatching_clip),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f))
                    ) {
                        Text(stringResource(R.string.mirror_close), color = Color.White, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoURI(Uri.parse(clip.uriString))
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    start()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "“${clip.affirmationText}”",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = clip.formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0B14)
@Composable
fun MirrorScreenPreview() {
    MaterialTheme {
        MirrorScreen()
    }
}
