package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.CorrectEmeraldDark
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OptionAColor
import com.example.ui.theme.OptionALip
import com.example.ui.theme.OptionBColor
import com.example.ui.theme.OptionBLip
import com.example.ui.theme.OptionCColor
import com.example.ui.theme.OptionCLip
import com.example.ui.theme.OptionDColor
import com.example.ui.theme.OptionDLip
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakGold
import com.example.ui.theme.StreakGoldDark
import com.example.ui.theme.TextbookCrimson
import com.example.ui.theme.TextbookIndigo
import com.example.ui.theme.TextbookLavender
import com.example.ui.theme.TextbookLavenderSoft
import com.example.ui.theme.WrongCrimson
import com.example.ui.theme.WrongCrimsonDark

data class OptionPalette(
    val face: Color,
    val lip: Color
)

fun optionPaletteForDisplayIndex(displayIndex: Int): OptionPalette = when (displayIndex % 4) {
    0 -> OptionPalette(OptionAColor, OptionALip)
    1 -> OptionPalette(OptionBColor, OptionBLip)
    2 -> OptionPalette(OptionCColor, OptionCLip)
    else -> OptionPalette(OptionDColor, OptionDLip)
}

@Composable
fun WaygroundOptionTile(
    displayIndex: Int,
    label: String,
    text: String,
    isAnswered: Boolean,
    isCorrectOption: Boolean,
    isSelectedOption: Boolean,
    isEliminated: Boolean,
    isWrongAttempted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = optionPaletteForDisplayIndex(displayIndex)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val targetFaceColor = when {
        isAnswered && isCorrectOption -> CorrectEmerald
        isAnswered && isSelectedOption && !isCorrectOption -> WrongCrimson
        isWrongAttempted -> WrongCrimson
        else -> palette.face
    }
    val targetLipColor = when {
        isAnswered && isCorrectOption -> CorrectEmeraldDark
        isAnswered && isSelectedOption && !isCorrectOption -> WrongCrimsonDark
        isWrongAttempted -> WrongCrimsonDark
        else -> palette.lip
    }
    val targetAlpha = when {
        isEliminated && !isAnswered -> 0.22f
        isWrongAttempted && !isAnswered -> 0.48f
        isAnswered && !isCorrectOption && !isSelectedOption -> 0.38f
        else -> 1f
    }

    val animatedFace by animateColorAsState(targetFaceColor, tween(220), label = "face")
    val animatedLip by animateColorAsState(targetLipColor, tween(220), label = "lip")
    val animatedAlpha by animateFloatAsState(targetAlpha, tween(220), label = "alpha")
    val pressOffsetY by animateFloatAsState(
        targetValue = if (isPressed && !isAnswered && !isEliminated && !isWrongAttempted) 3f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "press"
    )
    val revealScale by animateFloatAsState(
        targetValue = if (isAnswered && isCorrectOption) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    val shape = RoundedCornerShape(16.dp)
    val clickable = !isAnswered && !isEliminated && !isWrongAttempted

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(revealScale)
            .alpha(animatedAlpha)
            .testTag("quiz_option_$label")
    ) {
        // 3D Bottom Lip Layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .clip(shape)
                .background(animatedLip)
        )

        // Tactile Top Face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .offset(y = pressOffsetY.dp)
                .clip(shape)
                .background(animatedFace)
                .then(
                    if (isAnswered && isCorrectOption) {
                        Modifier.border(2.dp, Color.White.copy(alpha = 0.85f), shape)
                    } else if ((isAnswered && isSelectedOption && !isCorrectOption) || isWrongAttempted) {
                        Modifier.border(2.dp, Color.White.copy(alpha = 0.65f), shape)
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = clickable,
                    onClick = onClick
                )
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Letter badge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.22f))
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        lineHeight = 22.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )

                if (isAnswered && isCorrectOption) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Đáp án đúng",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else if ((isAnswered && isSelectedOption) || isWrongAttempted) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Đáp án sai",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WaygroundTimerBar(
    remainingMillis: Long,
    totalMillis: Long,
    isFrozen: Boolean,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val fraction = if (totalMillis > 0) {
        (remainingMillis.toFloat() / totalMillis.toFloat()).coerceIn(0f, 1f)
    } else 1f
    val animatedFraction by animateFloatAsState(fraction, tween(90), label = "timerBar")

    val barBrush = when {
        isFrozen -> Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8)))
        fraction < 0.25f -> Brush.horizontalGradient(listOf(WrongCrimson, Color(0xFFFF6B6B)))
        fraction < 0.55f -> Brush.horizontalGradient(listOf(StreakGold, Color(0xFFFFD166)))
        else -> Brush.horizontalGradient(listOf(CorrectEmerald, Color(0xFF38BDF8)))
    }
    val trackColor = if (isDark) Color.White.copy(alpha = 0.14f) else TextbookLavender.copy(alpha = 0.36f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedFraction)
                .clip(CircleShape)
                .background(barBrush)
        )
    }
}

@Composable
fun StreakFlamePill(
    streak: Int,
    multiplierLabel: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val scale by animateFloatAsState(
        targetValue = if (streak > 0) 1f else 0.94f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "streakScale"
    )
    val bgColor = when {
        isDark && streak >= 2 -> StreakFlame.copy(alpha = 0.24f)
        isDark -> Color.White.copy(alpha = 0.12f)
        streak >= 2 -> Color(0xFFFFF2DB)
        else -> Color.White.copy(alpha = 0.88f)
    }
    val borderColor = when {
        streak >= 2 -> StreakGold
        isDark -> Color.White.copy(alpha = 0.22f)
        else -> TextbookLavender
    }
    val textColor = if (isDark) Color.White else if (streak >= 2) Color(0xFF7A3E00) else TextbookIndigo
    val flameColor = when {
        streak >= 1 -> if (isDark) StreakGold else StreakFlame
        isDark -> Color.White.copy(alpha = 0.6f)
        else -> TextbookIndigo.copy(alpha = 0.45f)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.LocalFireDepartment,
            contentDescription = "Chuỗi đúng",
            tint = flameColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$streak",
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
            color = textColor
        )
        if (streak >= 2) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = multiplierLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (isDark) StreakGold else StreakGoldDark
            )
        }
    }
}

@Composable
fun PowerUpChip(
    label: String,
    remaining: Int,
    icon: ImageVector,
    enabled: Boolean,
    activeHighlight: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val containerColor = when {
        isDark && activeHighlight -> Color(0xFF38BDF8).copy(alpha = 0.28f)
        isDark && enabled && remaining > 0 -> Color.White.copy(alpha = 0.14f)
        isDark -> Color.White.copy(alpha = 0.06f)
        activeHighlight -> Color(0xFFE0F2FE)
        enabled && remaining > 0 -> Color.White.copy(alpha = 0.92f)
        else -> TextbookLavenderSoft.copy(alpha = 0.55f)
    }
    val borderColor = when {
        activeHighlight -> if (isDark) Color(0xFF7DD3FC) else Color(0xFF0284C7)
        isDark -> Color.White.copy(alpha = 0.22f)
        else -> TextbookLavender
    }
    val labelColor = if (isDark) Color.White else TextbookIndigo
    val iconColor = when {
        activeHighlight -> if (isDark) Color(0xFF7DD3FC) else Color(0xFF0284C7)
        isDark -> StreakGold
        else -> TextbookCrimson
    }
    val badgeBg = if (isDark) Color.Black.copy(alpha = 0.35f) else TextbookIndigo
    val contentAlpha = if (enabled && remaining > 0) 1f else 0.45f

    Surface(
        onClick = onClick,
        enabled = enabled && remaining > 0,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .alpha(contentAlpha)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(badgeBg)
            ) {
                Text(
                    text = "$remaining",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun FreezePill(freezeSecondsLeft: Int) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isDark) Color(0xFF0EA5E9).copy(alpha = 0.28f) else Color(0xFFE0F2FE))
            .border(1.dp, if (isDark) Color(0xFF7DD3FC) else Color(0xFF0284C7), CircleShape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.AcUnit,
            contentDescription = "Đóng băng thời gian",
            tint = if (isDark) Color(0xFF7DD3FC) else Color(0xFF0284C7),
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "${freezeSecondsLeft}s",
            style = MaterialTheme.typography.labelSmall,
            color = if (isDark) Color.White else Color(0xFF0C4A6E)
        )
    }
}

@Composable
fun MasteryRingCanvas(
    progress: Float,
    ringColor: Color,
    trackColor: Color,
    strokeWidth: Dp = 10.dp,
    centerContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 750),
        label = "masteryRing"
    )

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            centerContent()
        }
    }
}

@Composable
fun UserAvatar(
    avatarPath: String,
    fullName: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = avatarPath) {
        value = if (avatarPath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                try {
                    val file = File(avatarPath)
                    if (file.exists()) {
                        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                    } else null
                } catch (_: Throwable) {
                    null
                }
            }
        } else {
            null
        }
    }

    val initials = remember(fullName) {
        fullName.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .takeLast(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), CircleShape)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = "Ảnh đại diện của $fullName",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (initials.isNotBlank()) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.36f).sp
                ),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = "Ảnh đại diện mặc định",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}
