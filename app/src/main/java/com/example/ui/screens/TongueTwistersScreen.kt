package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.EnglishViewModel
import com.example.ui.SpokenTextNormalizer
import com.example.ui.components.AnimatedWindingConnector
import com.example.ui.components.MascotCoach
import com.example.ui.components.MascotState
import com.example.ui.components.PhoneticMouthGuideDialog
import com.example.ui.components.PronunciationFeedbackChips
import com.example.ui.components.SonicVoiceOrb
import com.example.ui.components.MapEmptySearchState
import com.example.ui.components.MapSearchBar
import com.example.ui.components.TactileMapHeaderBanner
import com.example.ui.components.WindingMapStationRow
import com.example.ui.components.filterMapItemsByQuery
import com.example.ui.components.resolvePhoneticGuideSound
import com.example.ui.ads.AdaptiveMapBanner
import com.example.ui.ads.LocalAdMobManager
import com.example.ui.ads.MapBannerPlacement
import com.example.ui.ads.findActivity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TongueTwistersScreen(
    viewModel: EnglishViewModel,
    modifier: Modifier = Modifier
) {
    val twisters by viewModel.tongueTwisters.collectAsState()
    val activeTwister by viewModel.activeTongueTwister.collectAsState()

    val isRecording by viewModel.isRecording.collectAsState()
    val liveAudioLevel by viewModel.liveAudioLevel.collectAsState()
    val isPlayingBack by viewModel.isPlayingBack.collectAsState()
    val isTtsSpeaking by viewModel.isTtsSpeaking.collectAsState()
    val selectedSpeed by viewModel.selectedSpeed.collectAsState()
    val lastScore by viewModel.lastScore.collectAsState()
    val scoredWords by viewModel.scoredWords.collectAsState()
    val alignedWordTimings by viewModel.alignedWordTimings.collectAsState()
    val playbackPositionSec by viewModel.playbackPositionSec.collectAsState()
    val missedWordsSummary by viewModel.missedWordsSummary.collectAsState()
    val unclearWordsSummary by viewModel.unclearWordsSummary.collectAsState()
    val extraWordsSummary by viewModel.extraWordsSummary.collectAsState()
    val isProcessingSpeech by viewModel.isProcessingSpeech.collectAsState()
    val adManager = LocalAdMobManager.current
    val activity = LocalContext.current.findActivity()

    var showMouthGuide by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val mapListState = rememberLazyListState()

    val currentIndex = remember(activeTwister, twisters) {
        val index = twisters.indexOfFirst { it.id == activeTwister?.id }
        if (index == -1) 0 else index
    }

    var scrollToTargetIndex by remember { mutableStateOf<Int?>(null) }
    val twistersCompletedCount = remember(twisters) { twisters.count { it.isCompleted || it.maxAccuracy >= 75 } }

    // Auto-scroll map to next uncompleted tongue twister or explicit target
    LaunchedEffect(activeTwister == null, twistersCompletedCount, scrollToTargetIndex) {
        if (activeTwister == null && twisters.isNotEmpty()) {
            val targetIdx = scrollToTargetIndex
                ?: twisters.indexOfFirst { !it.isCompleted && it.maxAccuracy < 75 }.takeIf { it >= 0 }
                ?: (twisters.size - 1)
            if (targetIdx in twisters.indices) {
                mapListState.animateScrollToItem(targetIdx)
            }
            scrollToTargetIndex = null
        }
    }

    // Intercept back button when in soundroom practice to return to that twister on the map
    BackHandler(enabled = (activeTwister != null)) {
        viewModel.cancelSpeechProcessing()
        if (currentIndex in twisters.indices) {
            scrollToTargetIndex = currentIndex
        }
        viewModel.activeTongueTwister.value = null
        viewModel.lastScore.value = null
        viewModel.scoredWords.value = emptyList()
        viewModel.recognizedText.value = ""
    }

    LaunchedEffect(activeTwister) {
        viewModel.lastScore.value = null
        viewModel.scoredWords.value = emptyList()
    }

    if (activeTwister == null) {
        // --- MAP VIEW OF TONGUE TWISTERS ---
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Tongue Twister Map",
                            fontWeight = FontWeight.Bold,
                            color = PolishNavy
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.goBack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = PolishNavy
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PolishBg
                    )
                )
            },
            bottomBar = {
                AdaptiveMapBanner(placement = MapBannerPlacement.TONGUE_TWISTER)
            },
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PolishBg)
                    .padding(innerPadding)
            ) {
                val twisterLipColor = Color(0xFF5B21B6)
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val filteredTwisters = remember(twisters, searchQuery) {
                    filterMapItemsByQuery(
                        items = twisters,
                        query = searchQuery,
                        numberOf = { idx, _ -> idx + 1 },
                        matchesText = { twister, q ->
                            twister.text.contains(q, ignoreCase = true) ||
                                twister.soundFocus.contains(q, ignoreCase = true)
                        }
                    )
                }

                LaunchedEffect(searchQuery) {
                    if (searchQuery.isNotBlank()) {
                        mapListState.scrollToItem(0)
                    }
                }

                TactileMapHeaderBanner(
                    badgeLabel = "ARTICULATION CHALLENGE PEAK",
                    subtitle = "Sharpen speed and clarity on tricky sound combinations across the peak trail.",
                    completedCount = twistersCompletedCount,
                    totalCount = twisters.size,
                    primaryColor = Violet600,
                    lipColor = twisterLipColor,
                    icon = Icons.Default.GraphicEq
                )

                MapSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search ${twisters.size} twisters or #number...",
                    accentColor = Violet600,
                    testTagName = "tongue_twisters_search_input"
                )

                if (filteredTwisters.isEmpty() && searchQuery.isNotBlank()) {
                    MapEmptySearchState(
                        query = searchQuery,
                        accentColor = Violet600,
                        onClearSearch = { searchQuery = "" }
                    )
                } else {
                    // Animated Winding Map Path
                    LazyColumn(
                        state = mapListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 48.dp, start = 16.dp, end = 16.dp)
                    ) {
                        itemsIndexed(filteredTwisters) { index, twister ->
                            val isCompleted = twister.isCompleted || twister.maxAccuracy >= 75
                            val isFirstUncompleted = filteredTwisters.indexOfFirst { !it.isCompleted && it.maxAccuracy < 75 } == index
                            val isActive = isFirstUncompleted || (filteredTwisters.all { it.isCompleted || it.maxAccuracy >= 75 } && index == 0)
                            val displayNumber = twisters.indexOfFirst { it.id == twister.id }.takeIf { it >= 0 }?.plus(1) ?: (index + 1)

                            WindingMapStationRow(
                                index = index,
                                number = displayNumber,
                                title = "Focus: ${twister.soundFocus.uppercase()}",
                                subtitle = twister.text,
                                score = if (twister.maxAccuracy > 0) twister.maxAccuracy else null,
                                isCompleted = isCompleted,
                                isActive = isActive,
                                accentColor = Violet600,
                                accentLipColor = twisterLipColor,
                                onClick = {
                                    viewModel.activeTongueTwister.value = twister
                                    viewModel.lastScore.value = null
                                    viewModel.scoredWords.value = emptyList()
                                }
                            )

                            if (index < filteredTwisters.size - 1) {
                                AnimatedWindingConnector(
                                    fromLeft = index % 2 == 0,
                                    isCompletedSegment = isCompleted,
                                    accentColor = Violet600
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        // --- PRACTICE VIEW ---
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Tongue Twister Soundroom",
                            fontWeight = FontWeight.Bold,
                            color = PolishNavy
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            viewModel.cancelSpeechProcessing()
                            if (currentIndex in twisters.indices) {
                                scrollToTargetIndex = currentIndex
                            }
                            viewModel.activeTongueTwister.value = null
                            viewModel.lastScore.value = null
                            viewModel.scoredWords.value = emptyList()
                            viewModel.recognizedText.value = ""
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = PolishNavy
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PolishBg
                    )
                )
            },
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            if (twisters.isNotEmpty()) {
                val twister = twisters.getOrNull(currentIndex) ?: twisters.first()
                val mascotState = when {
                    isRecording -> MascotState.LISTENING
                    lastScore != null && lastScore!! >= 75 -> MascotState.CELEBRATING
                    lastScore != null -> MascotState.ENCOURAGING
                    else -> MascotState.IDLE
                }
                val coachMessage = when {
                    isProcessingSpeech -> "Checking articulation..."
                    isRecording -> "Speak clearly & keep the rhythm!"
                    lastScore != null && lastScore!! >= 75 -> "Crisp articulation! ${lastScore}%"
                    lastScore != null -> "Try Slow pace once, then speed up!"
                    else -> "Check the Mouth Guide, then tap the orb"
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PolishBg)
                        .padding(innerPadding)
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Headline Carousel tracker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CHALLENGE ${currentIndex + 1} OF ${twisters.size}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = PolishTeal,
                                letterSpacing = 1.2.sp
                            )
                        )
                        Surface(
                            onClick = { showMouthGuide = true },
                            shape = RoundedCornerShape(12.dp),
                            color = PolishAmberBg,
                            border = BorderStroke(1.dp, Orange100)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RecordVoiceOver,
                                    contentDescription = "Open Mouth Guide",
                                    tint = Orange600,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Focus: ${twister.soundFocus.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Orange600
                                    )
                                )
                            }
                        }
                    }

                    // Tongue Twister core text display Card
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Slate100),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "SPEED DRILL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Slate500,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                            )
                            val displayTwisterText = remember(twister.text) {
                                SpokenTextNormalizer.normalizeToSpokenWords(twister.text)
                            }
                            Text(
                                text = displayTwisterText,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = PolishNavy,
                                    lineHeight = 32.sp
                                ),
                                modifier = Modifier.clickable { viewModel.speak(twister.text) }
                            )
                            if (twister.description.isNotEmpty()) {
                                Text(
                                    text = twister.description,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Slate500,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Playback Guide Speed Toggles
                            Text(
                                text = "HEAR AT YOUR PACE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Slate500,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val speeds = listOf(
                                    Triple("Slow", 0.6f, Icons.AutoMirrored.Filled.DirectionsWalk),
                                    Triple("Normal", 1.0f, Icons.AutoMirrored.Filled.DirectionsRun),
                                    Triple("Fast", 1.4f, Icons.Default.FlashOn)
                                )
                                speeds.forEach { (label, rate, icon) ->
                                    val active = selectedSpeed == rate
                                    FilterChip(
                                        selected = active,
                                        onClick = {
                                            viewModel.setPlaybackSpeed(rate)
                                            viewModel.speak(twister.text)
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = label,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = Slate50,
                                            labelColor = Slate500,
                                            iconColor = Slate500,
                                            selectedContainerColor = PolishTeal,
                                            selectedLabelColor = Color.White,
                                            selectedLeadingIconColor = Color.White
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = active,
                                            borderColor = Slate200
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FilledTonalButton(
                                    onClick = { viewModel.speak(twister.text) },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = if (isTtsSpeaking) Red500 else PolishTealBg,
                                        contentColor = if (isTtsSpeaking) Color.White else PolishTeal
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isTtsSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Hear Drill",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isTtsSpeaking) "Stop Audio" else "Hear Model",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                FilledTonalButton(
                                    onClick = { showMouthGuide = true },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = PolishIndigoBg,
                                        contentColor = PolishIndigoText
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Face,
                                        contentDescription = "Mouth Guide",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Mouth Guide", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    // --- MIC CONTROLS & DRILL ATTEMPT TRACKER ---
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Slate100),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MascotCoach(
                                state = mascotState,
                                audioLevel = liveAudioLevel,
                                coachMessage = coachMessage,
                                size = 70.dp
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Play voice
                                IconButton(
                                    onClick = { viewModel.playRecordedVoice() },
                                    enabled = lastScore != null && !isProcessingSpeech,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(
                                            when {
                                                isPlayingBack -> Red500
                                                lastScore != null -> PolishIndigoBg
                                                else -> Slate100
                                            },
                                            CircleShape
                                        )
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingBack) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlayingBack) "Stop playback" else "Play your recording",
                                        tint = when {
                                            isPlayingBack -> Color.White
                                            lastScore != null -> PolishIndigoText
                                            else -> Slate400
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                SonicVoiceOrb(
                                    isRecording = isRecording,
                                    audioLevel = liveAudioLevel,
                                    isProcessing = isProcessingSpeech,
                                    onClick = {
                                        if (isRecording) {
                                            viewModel.stopRecording(twister.text, "tongue_twister", twister.id)
                                        } else {
                                            viewModel.startRecording(twister.text, "tongue_twister")
                                        }
                                    },
                                    size = 62.dp,
                                    coreColor = when {
                                        isProcessingSpeech -> Orange500
                                        isRecording -> Red500
                                        else -> PolishTeal
                                    },
                                    glowColor = when {
                                        isProcessingSpeech -> Orange100
                                        isRecording -> Red400
                                        else -> Color(0xFF2DD4BF)
                                    },
                                    modifier = Modifier.testTag("twister_record_mic")
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                // Retry (or Stop Analyzing while processing)
                                IconButton(
                                    onClick = {
                                        if (isProcessingSpeech) {
                                            viewModel.cancelSpeechProcessing()
                                        } else {
                                            viewModel.lastScore.value = null
                                            viewModel.scoredWords.value = emptyList()
                                            viewModel.recognizedText.value = ""
                                        }
                                    },
                                    enabled = isProcessingSpeech || lastScore != null,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(
                                            when {
                                                isProcessingSpeech -> Color(0xFFFEE2E2)
                                                lastScore != null -> Slate100
                                                else -> Slate50
                                            },
                                            CircleShape
                                        )
                                        .testTag(if (isProcessingSpeech) "twister_dock_stop_analysis" else "twister_reset_button")
                                ) {
                                    Icon(
                                        imageVector = if (isProcessingSpeech) Icons.Default.Stop else Icons.Default.Refresh,
                                        contentDescription = if (isProcessingSpeech) "Stop analyzing" else "Retry",
                                        tint = when {
                                            isProcessingSpeech -> Red500
                                            lastScore != null -> PolishNavy
                                            else -> Slate400
                                        }
                                    )
                                }
                            }

                            Text(
                                text = when {
                                    isProcessingSpeech -> "Analyzing your audio... Tap Stop to cancel"
                                    isRecording -> "Recording... Speed read now!"
                                    lastScore != null -> "Tap the orb to try again"
                                    else -> "Tap the orb and read the tongue twister aloud"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = when {
                                        isProcessingSpeech -> Orange600
                                        isRecording -> Red500
                                        else -> Slate500
                                    },
                                    fontWeight = if (isProcessingSpeech || isRecording) FontWeight.Bold else FontWeight.Medium
                                )
                            )

                            if (lastScore != null) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp)
                                ) {
                                    if (currentIndex < twisters.size - 1) {
                                        Button(
                                            onClick = {
                                                val goNext: () -> Unit = {
                                                    viewModel.activeTongueTwister.value = twisters[currentIndex + 1]
                                                    viewModel.lastScore.value = null
                                                    viewModel.scoredWords.value = emptyList()
                                                    viewModel.recognizedText.value = ""
                                                }
                                                if (adManager != null) {
                                                    adManager.showInterstitialIfEligible(
                                                        activity = activity,
                                                        onBeforeShow = { viewModel.pauseAllAudioForAd() },
                                                        onContinue = goNext
                                                    )
                                                } else {
                                                    goNext()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = PolishTeal,
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Text("Next Lesson", color = Color.White, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Next Lesson",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            val finishToMap: () -> Unit = {
                                                if (currentIndex in twisters.indices) {
                                                    scrollToTargetIndex = currentIndex
                                                }
                                                viewModel.activeTongueTwister.value = null
                                                viewModel.lastScore.value = null
                                                viewModel.scoredWords.value = emptyList()
                                                viewModel.recognizedText.value = ""
                                            }
                                            if (adManager != null) {
                                                adManager.showInterstitialIfEligible(
                                                    activity = activity,
                                                    onBeforeShow = { viewModel.pauseAllAudioForAd() },
                                                    onContinue = finishToMap
                                                )
                                            } else {
                                                finishToMap()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Slate100,
                                            contentColor = PolishNavy
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text(
                                            text = "Finish (Map)",
                                            color = PolishNavy,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = isProcessingSpeech,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = PolishTealBg
                                    ),
                                    border = BorderStroke(1.dp, PolishTealLightBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = PolishTeal,
                                            strokeWidth = 2.5.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Analyzing speed drill...",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = PolishTeal
                                                )
                                            )
                                            Text(
                                                text = "Evaluating pronunciation and phonetics...",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Slate500
                                                )
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        FilledTonalButton(
                                            onClick = { viewModel.cancelSpeechProcessing() },
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = Color(0xFFFEE2E2),
                                                contentColor = Red500
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("twister_stop_analysis_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Stop,
                                                contentDescription = "Stop analyzing",
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Stop",
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            lastScore?.let { score ->
                                val isPassed = score >= 75
                                HorizontalDivider(color = Slate100)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "PRONUNCIATION SCORE",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Slate500
                                            )
                                        )
                                        Text(
                                            text = if (isPassed) "Drill Passed (>= 75%)" else "Need 75% to Complete",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPassed) Emerald600 else Orange600
                                            )
                                        )
                                    }
                                    Text(
                                        text = "$score%",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = when {
                                                score >= 75 -> Emerald600
                                                score >= 50 -> Orange600
                                                else -> Red500
                                            }
                                        )
                                    )
                                }

                                PronunciationFeedbackChips(
                                    alignedTimings = alignedWordTimings,
                                    fallbackScoredWords = scoredWords,
                                    playbackPositionSec = playbackPositionSec,
                                    isPlayingBack = isPlayingBack,
                                    missedWords = missedWordsSummary,
                                    unclearWords = unclearWordsSummary,
                                    extraWords = extraWordsSummary,
                                    onWordClick = { word -> viewModel.speak(word) }
                                )
                            }
                        }
                    }
                }

                if (showMouthGuide) {
                    PhoneticMouthGuideDialog(
                        initialSound = resolvePhoneticGuideSound(twister.soundFocus),
                        onDismiss = { showMouthGuide = false },
                        onSpeakWord = { word -> viewModel.speak(word) }
                    )
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No tongue twisters loaded.", color = Slate500)
                }
            }
        }
    }
}
