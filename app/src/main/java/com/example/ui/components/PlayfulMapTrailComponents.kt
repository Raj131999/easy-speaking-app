package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Orange600
import com.example.ui.theme.PolishNavy
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500

private val EmeraldLip = Color(0xFF047857)

@Composable
fun TactileMapHeaderBanner(
    badgeLabel: String,
    subtitle: String,
    completedCount: Int,
    totalCount: Int,
    primaryColor: Color,
    lipColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(bottom = 5.dp)
    ) {
        // 3D Bottom Lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 5.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(lipColor)
        )
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = primaryColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.18f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White.copy(alpha = 0.85f),
                            letterSpacing = 0.9.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (totalCount > 0) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AnimatedStarIcon(size = 15.dp, twinkle = completedCount > 0)
                            Text(
                                text = "$completedCount/$totalCount",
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
    }
}

@Composable
fun WindingMapStationRow(
    index: Int,
    number: Int,
    title: String,
    subtitle: String,
    score: Int? = null,
    isCompleted: Boolean,
    isActive: Boolean,
    accentColor: Color,
    accentLipColor: Color,
    customStatusText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isNodeOnLeft = index % 2 == 0
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffsetY by animateDpAsState(
        targetValue = if (isPressed) 5.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "mapNodePressY"
    )

    val nodeComposable: @Composable () -> Unit = {
        Playful3DMapNode(
            number = number,
            isCompleted = isCompleted,
            isActive = isActive,
            accentColor = accentColor,
            accentLipColor = accentLipColor,
            pressOffsetY = pressOffsetY,
            interactionSource = interactionSource,
            onClick = onClick
        )
    }

    val cardComposable: @Composable () -> Unit = {
        PlayfulMapStationCard(
            number = number,
            title = title,
            subtitle = subtitle,
            score = score,
            isCompleted = isCompleted,
            isActive = isActive,
            accentColor = accentColor,
            customStatusText = customStatusText,
            interactionSource = interactionSource,
            onClick = onClick
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isNodeOnLeft) {
            Spacer(modifier = Modifier.width(6.dp))
            nodeComposable()
            Spacer(modifier = Modifier.width(14.dp))
            Box(modifier = Modifier.weight(1f)) {
                cardComposable()
            }
        } else {
            Box(modifier = Modifier.weight(1f)) {
                cardComposable()
            }
            Spacer(modifier = Modifier.width(14.dp))
            nodeComposable()
            Spacer(modifier = Modifier.width(6.dp))
        }
    }
}

@Composable
private fun Playful3DMapNode(
    number: Int,
    isCompleted: Boolean,
    isActive: Boolean,
    accentColor: Color,
    accentLipColor: Color,
    pressOffsetY: androidx.compose.ui.unit.Dp,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "mapNodeActive")
    val haloScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mapHaloScale"
    )
    val haloAlpha by infinite.animateFloat(
        initialValue = 0.34f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mapHaloAlpha"
    )
    val calloutBob by infinite.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mapCalloutBob"
    )

    val capTopColor = when {
        isCompleted -> Emerald500
        isActive -> accentColor
        else -> Color.White
    }
    val capBottomColor = when {
        isCompleted -> Emerald600
        isActive -> accentColor.copy(alpha = 0.92f)
        else -> Color(0xFFF8FAFC)
    }
    val lipColor = when {
        isCompleted -> EmeraldLip
        isActive -> accentLipColor
        else -> Slate300
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (isActive && !isCompleted) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, accentColor),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .offset(y = calloutBob.dp)
                    .padding(bottom = 5.dp)
            ) {
                Text(
                    text = "START",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor,
                        fontSize = 10.sp,
                        letterSpacing = 0.7.sp
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(76.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .semantics {
                    contentDescription = when {
                        isCompleted -> "Station $number completed"
                        isActive -> "Station $number active"
                        else -> "Station $number"
                    }
                }
        ) {
            if (isActive) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .scale(haloScale)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = haloAlpha))
                )
            }

            // 3D Bottom Lip
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .offset(y = 5.dp)
                    .clip(CircleShape)
                    .background(lipColor)
            )

            // 3D Top Glossy Cap
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(58.dp)
                    .offset(y = pressOffsetY)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(capTopColor, capBottomColor))
                    )
            ) {
                if (isCompleted || isActive) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.28f),
                            startAngle = 210f,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(size.width * 0.14f, size.height * 0.12f),
                            size = Size(size.width * 0.72f, size.height * 0.56f),
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                when {
                    isCompleted -> {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    isActive -> {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    else -> {
                        Text(
                            text = number.toString(),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = PolishNavy
                            )
                        )
                    }
                }
            }

            // Twinkling star mini badge on completed stations
            if (isCompleted) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-2).dp, y = (-2).dp)
                ) {
                    AnimatedStarIcon(size = 20.dp, twinkle = true)
                }
            }
        }
    }
}

@Composable
private fun PlayfulMapStationCard(
    number: Int,
    title: String,
    subtitle: String,
    score: Int?,
    isCompleted: Boolean,
    isActive: Boolean,
    accentColor: Color,
    customStatusText: String?,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) Emerald50.copy(alpha = 0.72f) else Color.White
        ),
        border = BorderStroke(
            width = if (isCompleted || isActive) 1.5.dp else 1.dp,
            color = when {
                isCompleted -> Emerald500.copy(alpha = 0.5f)
                isActive -> accentColor.copy(alpha = 0.65f)
                else -> Slate200
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 4.dp else 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val badgeBg = when {
                isCompleted -> Emerald100
                isActive -> accentColor.copy(alpha = 0.12f)
                else -> Slate100
            }
            val badgeTextColor = when {
                isCompleted -> Emerald600
                isActive -> accentColor
                else -> Slate500
            }
            val badgeText = customStatusText ?: when {
                isCompleted -> "Completed"
                isActive -> "Up Next"
                else -> "Ready"
            }
            val badgeIcon = when {
                isCompleted -> Icons.Default.CheckCircle
                isActive -> Icons.Default.PlayCircle
                else -> Icons.Default.RadioButtonUnchecked
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = accentColor.copy(alpha = 0.11f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "#$number",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accentColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = badgeTextColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = badgeTextColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (score != null && score > 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        AnimatedStarIcon(size = 14.dp, twinkle = isCompleted)
                        Text(
                            text = "$score%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Orange600,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = PolishNavy
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Slate500,
                    fontSize = 11.5.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AnimatedWindingConnector(
    fromLeft: Boolean,
    isCompletedSegment: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "mapConnectorDash")
    val dashPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mapDashPhase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
    ) {
        val leftX = 44.dp.toPx()
        val rightX = size.width - 44.dp.toPx()
        val startX = if (fromLeft) leftX else rightX
        val endX = if (fromLeft) rightX else leftX
        val midY = size.height / 2f

        val path = Path().apply {
            moveTo(startX, 0f)
            cubicTo(startX, midY, endX, midY, endX, size.height)
        }

        drawPath(
            path = path,
            color = Slate200.copy(alpha = 0.65f),
            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = path,
            color = if (isCompletedSegment) Emerald500.copy(alpha = 0.72f) else accentColor.copy(alpha = 0.5f),
            style = Stroke(
                width = 3.2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(
                    intervals = floatArrayOf(11.dp.toPx(), 9.dp.toPx()),
                    phase = -dashPhase
                )
            )
        )
    }
}

fun parseSearchNumber(query: String): Int? {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return null
    val normalized = trimmed
        .removePrefix("#")
        .replace(Regex("(?i)^(no\\.?|num(ber)?|lesson|topic|item|paragraph|sentence|twister)\\s*"), "")
        .trim()
    return normalized.toIntOrNull()?.takeIf { it > 0 }
}

fun <T> filterMapItemsByQuery(
    items: List<T>,
    query: String,
    numberOf: (index: Int, item: T) -> Int,
    matchesText: (item: T, query: String) -> Boolean
): List<T> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return items
    val targetNumber = parseSearchNumber(trimmed)
    val exactNumberMatches = mutableListOf<T>()
    val textMatches = mutableListOf<T>()
    items.forEachIndexed { index, item ->
        val num = numberOf(index, item)
        if (targetNumber != null && num == targetNumber) {
            exactNumberMatches.add(item)
        } else if (matchesText(item, trimmed)) {
            textMatches.add(item)
        }
    }
    return exactNumberMatches + textMatches
}

@Composable
fun MapSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    accentColor: Color,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 14.sp,
                color = Slate400,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = if (query.isNotEmpty()) accentColor else Slate400,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("${testTagName}_clear")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = Slate500,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag(testTagName),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = accentColor,
            unfocusedBorderColor = Slate200,
            cursorColor = accentColor
        )
    )
}

@Composable
fun MapEmptySearchState(
    query: String,
    accentColor: Color,
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = Slate300,
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = "No results for \"$query\"",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = PolishNavy
            ),
            textAlign = TextAlign.Center
        )
        Text(
            text = "Try a different keyword or clear the search.",
            style = MaterialTheme.typography.bodySmall.copy(color = Slate500),
            textAlign = TextAlign.Center
        )
        TextButton(onClick = onClearSearch) {
            Text(
                text = "Clear Search",
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
