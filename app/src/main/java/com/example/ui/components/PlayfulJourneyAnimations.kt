package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProgress
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Orange100
import com.example.ui.theme.Orange50
import com.example.ui.theme.Orange500
import com.example.ui.theme.Orange600
import com.example.ui.theme.PolishAmberBg
import com.example.ui.theme.PolishAmberText
import com.example.ui.theme.PolishIndigoBg
import com.example.ui.theme.PolishIndigoText
import com.example.ui.theme.PolishNavy
import com.example.ui.theme.PolishTeal
import com.example.ui.theme.PolishTealBg
import com.example.ui.theme.PolishTealDark
import com.example.ui.theme.PolishTealLight
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose500
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate500
import com.example.ui.theme.Violet50
import com.example.ui.theme.Violet600
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val StarGoldBright = Color(0xFFFDE047)
private val StarGoldCore = Color(0xFFF59E0B)
private val StarGoldDeep = Color(0xFFD97706)
private val StarGoldBorder = Color(0xFFFDE68A)

internal fun DrawScope.drawFivePointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color,
    rotationDeg: Float = 0f
) {
    val path = Path()
    val angleStep = (PI / 5.0).toFloat()
    val startAngle = (-PI / 2.0).toFloat() + (rotationDeg * PI / 180.0).toFloat()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = startAngle + i * angleStep
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}

@Composable
fun AnimatedStarIcon(
    size: Dp = 20.dp,
    twinkle: Boolean = true,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "starTwinkle")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starPulse"
    )
    val tilt by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starTilt"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                if (twinkle) {
                    scaleX = pulse
                    scaleY = pulse
                    rotationZ = tilt
                }
            }
            .semantics { contentDescription = "Star" }
    ) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val outer = this.size.minDimension * 0.48f
        val inner = outer * 0.48f

        // Warm outer glow
        drawCircle(
            color = StarGoldBright.copy(alpha = 0.28f),
            radius = outer * 1.08f,
            center = c
        )
        // 3D drop edge
        drawFivePointStar(
            center = Offset(c.x, c.y + this.size.minDimension * 0.05f),
            outerRadius = outer,
            innerRadius = inner,
            color = StarGoldDeep
        )
        // Main golden star body
        drawFivePointStar(
            center = c,
            outerRadius = outer,
            innerRadius = inner,
            color = StarGoldCore
        )
        // Bright glossy inner core
        drawFivePointStar(
            center = Offset(c.x - outer * 0.05f, c.y - outer * 0.06f),
            outerRadius = outer * 0.66f,
            innerRadius = inner * 0.64f,
            color = StarGoldBright
        )
    }
}

@Composable
fun AnimatedStarCounterPill(
    stars: Int,
    modifier: Modifier = Modifier
) {
    val animatedCount by animateIntAsState(
        targetValue = stars,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "starCounterInt"
    )
    val popScale = remember { Animatable(1f) }
    var previousStars by remember { mutableIntStateOf(stars) }

    LaunchedEffect(stars) {
        if (stars > previousStars) {
            popScale.snapTo(1.28f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        previousStars = stars
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PolishAmberBg,
        border = BorderStroke(1.2.dp, StarGoldBorder),
        modifier = modifier
            .scale(popScale.value)
            .testTag("header_star_counter_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            AnimatedStarIcon(size = 18.dp, twinkle = stars > 0)
            Text(
                text = "$animatedCount",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = PolishAmberText
                )
            )
        }
    }
}

@Composable
fun AnimatedStreakPill(
    streak: Int,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "streakFlame")
    val flameScale by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flameScale"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Orange50,
        border = BorderStroke(1.2.dp, Orange100),
        modifier = modifier.testTag("header_streak_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = "Day streak",
                tint = Orange600,
                modifier = Modifier
                    .size(17.dp)
                    .scale(if (streak > 0) flameScale else 1f)
            )
            Text(
                text = "$streak",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Orange600
                )
            )
        }
    }
}

@Composable
fun StarCelebrationOverlay(
    starsEarned: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val burstProgress = remember { Animatable(0f) }
    val cardScale = remember { Animatable(0.76f) }
    val countedStars by animateIntAsState(
        targetValue = starsEarned,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "celebrationStarCount"
    )
    val infinite = rememberInfiniteTransition(label = "starSunburst")
    val sunRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sunRotation"
    )
    val emblemBounce by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emblemBounce"
    )

    LaunchedEffect(starsEarned) {
        burstProgress.snapTo(0f)
        cardScale.snapTo(0.76f)
        cardScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    LaunchedEffect(starsEarned) {
        burstProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(starsEarned) {
        delay(3200)
        onDismiss()
    }

    val buttonInteraction = remember { MutableInteractionSource() }
    val buttonPressed by buttonInteraction.collectIsPressedAsState()
    val buttonOffset by animateDpAsState(
        targetValue = if (buttonPressed) 4.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "continuePress"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PolishNavy.copy(alpha = 0.52f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("star_celebration_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Full-screen bursting stars & confetti particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = burstProgress.value
            val cx = size.width / 2f
            val cy = size.height * 0.44f
            val particleColors = listOf(
                StarGoldBright,
                StarGoldCore,
                Color(0xFF2DD4BF),
                Color(0xFF818CF8),
                Color(0xFFFB7185),
                Orange500
            )
            for (i in 0 until 18) {
                val angle = (i * (360f / 18f)) * (PI / 180.0)
                val dist = (90f + (i % 4) * 58f) * t * density
                val gravity = 46f * t * t * density
                val px = cx + (cos(angle) * dist).toFloat()
                val py = cy + (sin(angle) * dist).toFloat() + gravity
                val alpha = (1f - t).coerceIn(0f, 1f)
                val starRadius = (8f + (i % 3) * 4f) * density * (1f - t * 0.35f)
                val color = particleColors[i % particleColors.size].copy(alpha = alpha)
                if (i % 2 == 0) {
                    drawFivePointStar(
                        center = Offset(px, py),
                        outerRadius = starRadius,
                        innerRadius = starRadius * 0.48f,
                        color = color,
                        rotationDeg = t * 180f + i * 24f
                    )
                } else {
                    drawCircle(
                        color = color,
                        radius = starRadius * 0.45f,
                        center = Offset(px, py)
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .scale(cardScale.value)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Sunburst + Celebrating Mascot + Floating Golden Star Emblem
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(136.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        rotate(sunRotation, pivot = c) {
                            for (ray in 0 until 10) {
                                rotate(ray * 36f, pivot = c) {
                                    drawLine(
                                        color = StarGoldBright.copy(alpha = 0.45f),
                                        start = Offset(c.x, c.y - size.minDimension * 0.24f),
                                        end = Offset(c.x, c.y - size.minDimension * 0.48f),
                                        strokeWidth = 6.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }

                    MascotCoach(
                        state = MascotState.CELEBRATING,
                        size = 94.dp
                    )

                    // Orbiting golden star emblem
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-6).dp, y = 4.dp)
                            .scale(emblemBounce)
                    ) {
                        AnimatedStarIcon(size = 34.dp, twinkle = true)
                    }
                }

                Text(
                    text = "Star Reward Earned!",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = PolishNavy
                    ),
                    textAlign = TextAlign.Center
                )

                // Big Animated Star Reward Pill
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PolishAmberBg,
                    border = BorderStroke(2.dp, StarGoldCore.copy(alpha = 0.55f)),
                    modifier = Modifier.scale(emblemBounce)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedStarIcon(size = 26.dp, twinkle = true)
                        Text(
                            text = "+$countedStars Stars",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = PolishAmberText
                            )
                        )
                    }
                }

                Text(
                    text = "Awesome speaking! Your fluency and pronunciation keep shining.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Slate500,
                        textAlign = TextAlign.Center
                    )
                )

                // Tactile 3D Continue Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("star_celebration_continue_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .align(Alignment.BottomCenter)
                            .clip(RoundedCornerShape(16.dp))
                            .background(PolishTealDark)
                    )
                    Surface(
                        onClick = onDismiss,
                        interactionSource = buttonInteraction,
                        shape = RoundedCornerShape(16.dp),
                        color = PolishTeal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .offset(y = buttonOffset)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Continue",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class CourseStation(
    val id: String,
    val title: String,
    val subtitle: String,
    val done: Int,
    val total: Int,
    val progress: Float,
    val icon: ImageVector,
    val primaryColor: Color,
    val lipColor: Color,
    val softBg: Color,
    val xBias: Float, // -1f (left) .. 0f (center) .. +1f (right)
    val onClick: () -> Unit
)

@Composable
fun WindingCoursePath(
    grammarComp: Float,
    grammarDone: Int,
    grammarTotal: Int,
    convComp: Float,
    convDone: Int,
    convTotal: Int,
    sentenceComp: Float,
    sentenceDone: Int,
    sentenceTotal: Int,
    paraComp: Float,
    paraDone: Int,
    paraTotal: Int,
    twisterComp: Float,
    twisterDone: Int,
    twisterTotal: Int,
    onGrammarTap: () -> Unit,
    onConversationTap: () -> Unit,
    onSentencesTap: () -> Unit,
    onParagraphTap: () -> Unit,
    onTwisterTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stations = listOf(
        CourseStation(
            id = "grammar",
            title = "Grammar Lessons",
            subtitle = "Syllable stress & natural speech",
            done = grammarDone,
            total = grammarTotal,
            progress = grammarComp,
            icon = Icons.AutoMirrored.Filled.MenuBook,
            primaryColor = PolishIndigoText,
            lipColor = Color(0xFF3730A3),
            softBg = PolishIndigoBg,
            xBias = -0.34f,
            onClick = onGrammarTap
        ),
        CourseStation(
            id = "conversation",
            title = "Conversation Sets",
            subtitle = "Real-life speaking roleplay",
            done = convDone,
            total = convTotal,
            progress = convComp,
            icon = Icons.Default.RecordVoiceOver,
            primaryColor = PolishTeal,
            lipColor = PolishTealDark,
            softBg = PolishTealBg,
            xBias = 0.28f,
            onClick = onConversationTap
        ),
        CourseStation(
            id = "sentences",
            title = "Daily Sentences",
            subtitle = "Daily fluency workouts",
            done = sentenceDone,
            total = sentenceTotal,
            progress = sentenceComp,
            icon = Icons.Default.Bolt,
            primaryColor = Orange500,
            lipColor = Color(0xFFC2410C),
            softBg = PolishAmberBg,
            xBias = -0.32f,
            onClick = onSentencesTap
        ),
        CourseStation(
            id = "paragraph",
            title = "Paragraph Reading",
            subtitle = "Flow, rhythm & intonation",
            done = paraDone,
            total = paraTotal,
            progress = paraComp,
            icon = Icons.Default.Article,
            primaryColor = Rose500,
            lipColor = Color(0xFFBE123C),
            softBg = Rose50,
            xBias = 0.30f,
            onClick = onParagraphTap
        ),
        CourseStation(
            id = "twisters",
            title = "Tongue Twisters",
            subtitle = "Crisp articulation drills",
            done = twisterDone,
            total = twisterTotal,
            progress = twisterComp,
            icon = Icons.Default.GraphicEq,
            primaryColor = Violet600,
            lipColor = Color(0xFF5B21B6),
            softBg = Violet50,
            xBias = -0.10f,
            onClick = onTwisterTap
        )
    )

    val activeIndex = remember(grammarComp, convComp, sentenceComp, paraComp, twisterComp) {
        stations.indexOfFirst { it.progress < 1f }.let { if (it == -1) 0 else it }
    }

    val totalDoneAll = grammarDone + convDone + sentenceDone + paraDone + twisterDone
    val totalAll = (grammarTotal + convTotal + sentenceTotal + paraTotal + twisterTotal).coerceAtLeast(1)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("winding_course_path"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 3D Tactile Unit Banner (Playful Journey Header)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
        ) {
            // 3D Bottom Lip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .matchParentSize()
                    .offset(y = 5.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(PolishTealDark)
            )
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PolishTeal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SPEAKING JOURNEY • STAGE 1",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = PolishTealLight,
                                letterSpacing = 1.1.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Build Confident English Fluency",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AnimatedStarIcon(size = 16.dp, twinkle = true)
                            Text(
                                text = "$totalDoneAll/$totalAll",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // Winding S-Curve Trail with 3D Tactile Nodes, Star Chest & Mascot
        val infinitePath = rememberInfiniteTransition(label = "pathDash")
        val dashPhase by infinitePath.animateFloat(
            initialValue = 0f,
            targetValue = 48f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "dashPhase"
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            // Smooth S-curve animated dashed connectors behind stations
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .padding(vertical = 44.dp)
            ) {
                val centerX = size.width / 2f
                val maxSwing = size.width * 0.24f
                val rowBiases = stations.map { it.xBias }
                val stepY = size.height / (rowBiases.size - 1).coerceAtLeast(1)

                val curvePath = Path()
                rowBiases.forEachIndexed { idx, bias ->
                    val x = centerX + bias * maxSwing
                    val y = idx * stepY
                    if (idx == 0) {
                        curvePath.moveTo(x, y)
                    } else {
                        val prevX = centerX + rowBiases[idx - 1] * maxSwing
                        val prevY = (idx - 1) * stepY
                        val midY = (prevY + y) / 2f
                        curvePath.cubicTo(prevX, midY, x, midY, x, y)
                    }
                }

                // Soft track halo
                drawPath(
                    path = curvePath,
                    color = Slate200.copy(alpha = 0.65f),
                    style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                )
                // Animated flowing dashed highlight
                drawPath(
                    path = curvePath,
                    color = PolishTeal.copy(alpha = 0.5f),
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(14.dp.toPx(), 10.dp.toPx()),
                            phase = -dashPhase
                        )
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                stations.forEachIndexed { index, station ->
                    WindingStationRow(
                        station = station,
                        isNextUp = index == activeIndex
                    )
                }
            }
        }
    }
}

@Composable
private fun WindingStationRow(
    station: CourseStation,
    isNextUp: Boolean
) {
    val nodeOnLeft = station.xBias < 0f
    val labelCard: @Composable () -> Unit = {
        Surface(
            onClick = station.onClick,
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(
                width = if (isNextUp) 1.5.dp else 1.dp,
                color = if (isNextUp) station.primaryColor.copy(alpha = 0.5f) else Slate100
            ),
            shadowElevation = if (isNextUp) 4.dp else 1.dp,
            modifier = Modifier
                .width(178.dp)
                .testTag("path_card_${station.id}")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = station.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = PolishNavy
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = station.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Slate500,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = StarGoldCore,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${station.done}/${station.total} · ${(station.progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = station.primaryColor
                        )
                    )
                }
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (nodeOnLeft) Arrangement.Start else Arrangement.End
    ) {
        if (nodeOnLeft) {
            Spacer(modifier = Modifier.width(if (station.xBias < -0.2f) 10.dp else 30.dp))
            Tactile3DPathNode(station = station, isNextUp = isNextUp)
            Spacer(modifier = Modifier.width(14.dp))
            labelCard()
        } else {
            labelCard()
            Spacer(modifier = Modifier.width(14.dp))
            Tactile3DPathNode(station = station, isNextUp = isNextUp)
            Spacer(modifier = Modifier.width(10.dp))
        }
    }
}

@Composable
private fun Tactile3DPathNode(
    station: CourseStation,
    isNextUp: Boolean
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffsetY by animateDpAsState(
        targetValue = if (isPressed) 6.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "nodePressY"
    )
    val animatedProgress by animateFloatAsState(
        targetValue = station.progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "nodeProgressArc"
    )

    val infinite = rememberInfiniteTransition(label = "activeNodePulse")
    val haloScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloScale"
    )
    val haloAlpha by infinite.animateFloat(
        initialValue = 0.36f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloAlpha"
    )
    val calloutBob by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "calloutBob"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (isNextUp) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, station.primaryColor),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .offset(y = calloutBob.dp)
                    .padding(bottom = 6.dp)
            ) {
                Text(
                    text = if (station.done > 0) "CONTINUE" else "START",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = station.primaryColor,
                        letterSpacing = 0.8.sp
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(92.dp)
                .testTag("path_node_${station.id}")
        ) {
            // Active pulsing halo ring
            if (isNextUp) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .scale(haloScale)
                        .clip(CircleShape)
                        .background(station.primaryColor.copy(alpha = haloAlpha))
                )
            }

            // Outer circular progress ring
            Canvas(modifier = Modifier.size(90.dp)) {
                val strokeW = 5.dp.toPx()
                drawArc(
                    color = Slate200.copy(alpha = 0.7f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                if (animatedProgress > 0f) {
                    drawArc(
                        color = StarGoldCore,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
            }

            // 3D Extruded Tactile Circular Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = station.onClick
                    )
                    .semantics {
                        contentDescription = "${station.title}, ${station.done} of ${station.total} completed"
                    }
            ) {
                // Bottom 3D lip
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .offset(y = 6.dp)
                        .clip(CircleShape)
                        .background(station.lipColor)
                )

                // Top glossy 3D cap
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(66.dp)
                        .offset(y = pressOffsetY)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    station.primaryColor.copy(alpha = 0.92f),
                                    station.primaryColor
                                )
                            )
                        )
                ) {
                    // Glossy specular top arc (Duolingo-inspired tactile polish)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.28f),
                            startAngle = 210f,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(size.width * 0.14f, size.height * 0.12f),
                            size = Size(size.width * 0.72f, size.height * 0.56f),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Icon(
                        imageVector = station.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Completed golden star mini-badge
            if (station.progress >= 1f) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-2).dp, y = (-2).dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Emerald500)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            } else if (station.done > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-2).dp, y = (-2).dp)
                ) {
                    AnimatedStarIcon(size = 22.dp, twinkle = true)
                }
            }
        }
    }
}
