package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Calendar
import com.example.model.ChapterUnit
import com.example.model.PhilosophyTopic
import com.example.model.QuizMode
import com.example.model.UserProfile
import com.example.ui.components.MasteryRingCanvas
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OptionAColor
import com.example.ui.theme.OptionBColor
import com.example.ui.theme.OptionCColor
import com.example.ui.theme.OptionDColor
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakGold
import com.example.ui.theme.TextbookCrimson
import com.example.ui.theme.TextbookIndigo
import com.example.ui.theme.TextbookIndigoMid
import com.example.ui.theme.TextbookLavender
import com.example.ui.theme.TextbookLavenderSoft
import com.example.ui.theme.WrongCrimson
import com.example.viewmodel.ChapterUnitStat
import com.example.viewmodel.HomeDashboardUiState
import com.example.viewmodel.TopicStat

@Composable
fun HomeScreen(
    state: HomeDashboardUiState,
    profile: UserProfile,
    onStartMode: (QuizMode, Int, Int) -> Unit,
    onStartChapterUnit: (ChapterUnit) -> Unit,
    onOpenBankWithWrongFilter: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMasteryGoalDialog by remember { mutableStateOf(false) }
    var selectedMasteryGoal by remember { mutableStateOf(80) }
    var showNoWrongDialog by remember { mutableStateOf(false) }

    if (state.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val level = (state.gamification.totalXp / 250) + 1
    val rankTitle = when {
        state.masteredCount >= 240 -> "Bậc thầy Triết học"
        state.masteredCount >= 120 -> "Chiến binh Biện chứng"
        state.masteredCount >= 40 -> "Học giả Duy vật"
        else -> "Tân binh Ôn thi"
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 0. Student Greeting Strip (Simple clean greeting without background or landmark annotation)
            if (profile.fullName.isNotBlank()) {
                item {
                    val detailText = listOf(profile.faculty, profile.className)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        UserAvatar(
                            avatarPath = profile.avatarPath,
                            fullName = profile.fullName,
                            size = 46.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Xin chào, ${profile.fullName}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (detailText.isNotBlank()) {
                                Text(
                                    text = detailText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 0b. Daily Ho Chi Minh Self-Study Quote Card
            item {
                DailyHoChiMinhQuoteCard()
            }

            // 1. Textbook Hero Banner
            item {
                HeroBannerCard(
                    rankTitle = rankTitle,
                    level = level,
                    xp = state.gamification.totalXp,
                    dailyStreak = state.gamification.dailyStreak,
                    masteredCount = state.masteredCount,
                    totalQuestions = state.totalQuestions,
                    accuracyPercent = state.overallAccuracyPercent
                )
            }

            // 2. Section Header: Game Modes + Quick Sound Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Đấu trường ôn luyện",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${state.totalQuestions} câu chuẩn",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            onClick = onToggleSound,
                            shape = CircleShape,
                            color = if (state.settings.soundEnabled) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_sound_toggle_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.settings.soundEnabled) {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeOff
                                    },
                                    contentDescription = if (state.settings.soundEnabled) {
                                        "Tắt âm thanh ứng dụng"
                                    } else {
                                        "Bật âm thanh ứng dụng"
                                    },
                                    tint = if (state.settings.soundEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Featured Recommended Mode + 3 Core Modes
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Featured: Chế độ Thực hành (highlighted)
                    FeaturedPracticeModeCard(
                        onClick = { onStartMode(QuizMode.PRACTICE, 0, 80) }
                    )

                    val correctCard = ModeCardData(
                        title = QuizMode.CORRECT_MASTERY.title,
                        subtitle = QuizMode.CORRECT_MASTERY.subtitle,
                        badgeText = "300 câu • Mục tiêu 80–100%",
                        icon = Icons.Rounded.Verified,
                        accentColor = OptionAColor,
                        testTag = "mode_correct_mastery",
                        onClick = { showMasteryGoalDialog = true }
                    )
                    val testCard = ModeCardData(
                        title = QuizMode.TEST_EXAM.title,
                        subtitle = QuizMode.TEST_EXAM.subtitle,
                        badgeText = "16 câu • 60s/câu",
                        icon = Icons.Rounded.LockClock,
                        accentColor = TextbookCrimson,
                        testTag = "mode_test_exam",
                        onClick = { onStartMode(QuizMode.TEST_EXAM, 0, 80) }
                    )
                    val retryCard = ModeCardData(
                        title = QuizMode.RETRY_WRONG.title,
                        subtitle = QuizMode.RETRY_WRONG.subtitle,
                        badgeText = if (state.wrongReviewCount > 0) "${state.wrongReviewCount} câu sai" else "0 câu sai",
                        icon = Icons.Rounded.Replay,
                        accentColor = if (state.wrongReviewCount > 0) OptionCColor else CorrectEmerald,
                        testTag = "mode_retry_wrong",
                        onClick = {
                            if (state.wrongReviewCount > 0) {
                                onStartMode(QuizMode.RETRY_WRONG, 0, 80)
                            } else {
                                showNoWrongDialog = true
                            }
                        }
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GameModeCard(correctCard, Modifier.weight(1f))
                        GameModeCard(testCard, Modifier.weight(1f))
                    }

                    WideModeCard(data = retryCard)
                }
            }

            // 4. Bookmarked Quick Card (if user saved questions)
            if (state.bookmarkedCount > 0) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStartMode(QuizMode.BOOKMARKED, 0, 80) }
                            .testTag("mode_bookmarked")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StreakGold)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = "Bộ câu đã lưu",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ôn tập Bộ Câu Đã Lưu (${state.bookmarkedCount})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Những câu trọng tâm bạn đã gắn sao",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Bắt đầu",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // 5. Section Header: Ôn luyện theo Chương
            item {
                Column {
                    Text(
                        text = "Ôn luyện theo Chương",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Chia theo Chương I, Chương II và Chương III từ bộ 300 câu (gỡ điểm mỗi 10 câu)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 6. Chapter Cards (Chương I, II, III with 3 sub-units each)
            items(state.topicStats.size) { index ->
                val stat = state.topicStats[index]
                TopicDeckCard(
                    stat = stat,
                    onPlayTopic = { onStartMode(QuizMode.TOPIC_PRACTICE, stat.topic.id, 80) },
                    onPlayUnit = onStartChapterUnit
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showMasteryGoalDialog) {
        AlertDialog(
            onDismissRequest = { showMasteryGoalDialog = false },
            title = {
                Text(
                    text = "Đặt mục tiêu thông thạo",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Chọn mức độ thông thạo mục tiêu cho phiên Chế độ Câu đúng (300 câu xáo trộn, không tính giờ, chọn 1 đáp án và câu sai sẽ vòng lại đến khi đúng):",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(80, 90, 100).forEach { target ->
                            val isSelected = selectedMasteryGoal == target
                            Surface(
                                onClick = { selectedMasteryGoal = target },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .testTag("mastery_goal_$target")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$target%",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMasteryGoalDialog = false
                        onStartMode(QuizMode.CORRECT_MASTERY, 0, selectedMasteryGoal)
                    },
                    modifier = Modifier.testTag("start_mastery_mode_button")
                ) {
                    Text("Bắt đầu ($selectedMasteryGoal%)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMasteryGoalDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    if (showNoWrongDialog) {
        AlertDialog(
            onDismissRequest = { showNoWrongDialog = false },
            title = { Text("Chưa có câu làm sai") },
            text = {
                Text("Tuyệt vời! Hiện tại bạn chưa có câu trả lời sai nào cần thử lại. Hãy luyện tập trong Chế độ Thực hành hoặc xem toàn bộ ngân hàng câu hỏi nhé.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNoWrongDialog = false
                        onStartMode(QuizMode.PRACTICE, 0, 80)
                    }
                ) {
                    Text("Vào Chế độ Thực hành")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showNoWrongDialog = false
                        onOpenBankWithWrongFilter()
                    }
                ) {
                    Text("Xem Ngân hàng")
                }
            }
        )
    }
}

@Composable
private fun HeroBannerCard(
    rankTitle: String,
    level: Int,
    xp: Int,
    dailyStreak: Int,
    masteredCount: Int,
    totalQuestions: Int,
    accuracyPercent: Int
) {
    val progress = if (totalQuestions > 0) masteredCount.toFloat() / totalQuestions.toFloat() else 0f
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val bgBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF21104F), Color(0xFF2E176B), Color(0xFF1A0D3F))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFE7DDF6), Color(0xFFFFFFFF), Color(0xFFDFD2F2))
        )
    }
    val cardBorderColor = if (isDark) TextbookLavender.copy(alpha = 0.28f) else TextbookLavender
    val titleColor = if (isDark) Color(0xFFFF6B6B) else TextbookCrimson
    val subtitleColor = if (isDark) Color(0xFFE5DCFA) else TextbookIndigo
    val ribbonBg = if (isDark) TextbookLavender.copy(alpha = 0.24f) else TextbookLavender.copy(alpha = 0.72f)
    val ribbonTextColor = if (isDark) Color.White else TextbookIndigo
    val ringColor = if (isDark) CorrectEmerald else TextbookIndigoMid
    val ringTrackColor = if (isDark) Color.White.copy(alpha = 0.16f) else TextbookLavenderSoft
    val ringTextColor = if (isDark) Color.White else TextbookIndigo

    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.2.dp, cardBorderColor),
        shadowElevation = if (isDark) 0.dp else 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .drawBehind {
                    // Sweeping textbook lavender wave paths at the bottom
                    val wave1 = Path().apply {
                        moveTo(0f, size.height * 0.72f)
                        quadraticTo(
                            size.width * 0.35f, size.height * 0.56f,
                            size.width * 0.72f, size.height * 0.80f
                        )
                        quadraticTo(
                            size.width * 0.88f, size.height * 0.90f,
                            size.width, size.height * 0.74f
                        )
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(
                        path = wave1,
                        color = TextbookLavender.copy(alpha = if (isDark) 0.14f else 0.35f)
                    )

                    val wave2 = Path().apply {
                        moveTo(0f, size.height * 0.84f)
                        quadraticTo(
                            size.width * 0.45f, size.height * 0.98f,
                            size.width, size.height * 0.68f
                        )
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(
                        path = wave2,
                        color = TextbookIndigo.copy(alpha = if (isDark) 0.22f else 0.10f)
                    )
                }
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(topEnd = 14.dp, bottomStart = 14.dp, topStart = 4.dp, bottomEnd = 4.dp),
                            color = ribbonBg
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (isDark) StreakGold else TextbookIndigo,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "GIÁO TRÌNH • Cấp $level • $xp XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ribbonTextColor
                                )
                            }
                        }

                        if (dailyStreak > 0) {
                            Surface(
                                shape = CircleShape,
                                color = TextbookCrimson.copy(alpha = if (isDark) 0.55f else 0.14f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = "Chuỗi ngày",
                                        tint = if (isDark) StreakGold else TextbookCrimson,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${dailyStreak}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isDark) Color.White else TextbookCrimson
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Triết học Mác - Lênin",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = titleColor
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "$rankTitle • Chính xác $accuracyPercent%",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = subtitleColor
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                MasteryRingCanvas(
                    progress = progress,
                    ringColor = ringColor,
                    trackColor = ringTrackColor,
                    strokeWidth = 9.dp,
                    modifier = Modifier.size(86.dp),
                    centerContent = {
                        Text(
                            text = "$masteredCount",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ringTextColor
                        )
                        Text(
                            text = "/$totalQuestions",
                            style = MaterialTheme.typography.labelSmall,
                            color = ringTextColor.copy(alpha = 0.78f)
                        )
                    }
                )
            }
        }
    }
}

private data class ModeCardData(
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val icon: ImageVector,
    val accentColor: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
private fun FeaturedPracticeModeCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bgBrush = if (isDark) {
        Brush.linearGradient(listOf(Color(0xFF331B73), Color(0xFF1F114A)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFEDE6FA), Color(0xFFFFFFFF), Color(0xFFE7DDF6)))
    }
    val borderColor = if (isDark) TextbookLavender.copy(alpha = 0.7f) else TextbookIndigo
    val titleColor = if (isDark) Color.White else TextbookIndigo
    val subtitleColor = if (isDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.8.dp, borderColor),
        shadowElevation = if (isDark) 0.dp else 5.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("mode_practice_featured")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = TextbookCrimson
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = StreakGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "KHUYÊN DÙNG",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (isDark) Color.White.copy(alpha = 0.14f) else TextbookLavenderSoft
                ) {
                    Text(
                        text = "300 câu • Gỡ điểm mỗi 10 câu",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isDark) Color.White else TextbookIndigo,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isDark) TextbookLavender else TextbookIndigo)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = QuizMode.PRACTICE.title,
                        tint = if (isDark) TextbookIndigo else Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = QuizMode.PRACTICE.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = titleColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = QuizMode.PRACTICE.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = subtitleColor
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Xáo trộn ngẫu nhiên • Không giới hạn thời gian",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) StreakGold else TextbookIndigoMid,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (isDark) StreakGold else TextbookIndigo
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Luyện ngay",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isDark) TextbookIndigo else Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = if (isDark) TextbookIndigo else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WideModeCard(
    data: ModeCardData,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = data.onClick)
            .testTag(data.testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(data.accentColor.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = data.icon,
                    contentDescription = data.title,
                    tint = data.accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = data.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = data.accentColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = data.badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = data.accentColor,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = data.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Bắt đầu",
                tint = data.accentColor
            )
        }
    }
}

@Composable
private fun GameModeCard(
    data: ModeCardData,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
            .height(168.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = data.onClick)
            .testTag(data.testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(data.accentColor.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = data.icon,
                        contentDescription = data.title,
                        tint = data.accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = data.accentColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = data.badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = data.accentColor,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column {
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = data.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TopicDeckCard(
    stat: TopicStat,
    onPlayTopic: () -> Unit,
    onPlayUnit: (ChapterUnit) -> Unit
) {
    val (accent, icon) = when (stat.topic) {
        PhilosophyTopic.BASICS -> OptionAColor to Icons.Rounded.HistoryEdu
        PhilosophyTopic.DIALECTICS -> MaterialTheme.colorScheme.primary to Icons.Rounded.Psychology
        PhilosophyTopic.HISTORICAL -> OptionBColor to Icons.Rounded.Public
        PhilosophyTopic.ALL -> MaterialTheme.colorScheme.primary to Icons.Rounded.MenuBook
    }
    val progress = if (stat.totalCount > 0) stat.masteredCount.toFloat() / stat.totalCount.toFloat() else 0f

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("topic_card_${stat.topic.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.15f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = stat.topic.fullTitle,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stat.topic.fullTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${stat.topic.subtitle} • ${stat.totalCount} câu",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    onClick = onPlayTopic,
                    shape = RoundedCornerShape(14.dp),
                    color = accent,
                    modifier = Modifier.testTag("play_whole_chapter_${stat.topic.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Ôn cả ${stat.topic.shortTitle}",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "Cả chương",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Đã thuộc ${stat.masteredCount}/${stat.totalCount} câu",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (stat.wrongCount > 0) {
                    Text(
                        text = "${stat.wrongCount} câu cần ôn",
                        style = MaterialTheme.typography.labelMedium,
                        color = WrongCrimson
                    )
                } else {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            if (stat.unitStats.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    stat.unitStats.forEach { unitStat ->
                        ChapterUnitRow(
                            unitStat = unitStat,
                            accent = accent,
                            onClick = { onPlayUnit(unitStat.unit) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterUnitRow(
    unitStat: ChapterUnitStat,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chapter_unit_${unitStat.unit.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = unitStat.unit.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = unitStat.unit.shortSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${unitStat.totalCount} câu",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "Đã thuộc ${unitStat.masteredCount}/${unitStat.totalCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.15f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Luyện ${unitStat.unit.title}",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private val HO_CHI_MINH_DAILY_QUOTES = listOf(
    "\"Thanh niên là người chủ tương lai của nước nhà. Thật vậy, nước nhà thịnh hay suy, yếu hay mạnh một phần lớn là do các thanh niên.\" – Hồ Chí Minh",
    "\"Học hỏi là một việc phải tiếp tục suốt đời. Suốt đời phải gắn liền lý luận với công tác thực tế.\" – Hồ Chí Minh",
    "\"Không có việc gì khó, chỉ sợ lòng không bền, đào núi và lấp biển, quyết chí ắt làm nên.\" – Hồ Chí Minh",
    "\"Học để làm việc, làm người, làm cán bộ. Học để phụng sự đoàn thể, giai cấp và nhân dân, Tổ quốc và nhân loại.\" – Hồ Chí Minh",
    "\"Đường đời là một chiếc thang không có nấc chót, việc học là một quyển vở không có trang cuối cùng.\" – Hồ Chí Minh",
    "\"Lấy tự học làm cốt. Phải nâng cao trình độ văn hóa, lý luận để làm tốt công việc của mình.\" – Hồ Chí Minh",
    "\"Một dân tộc dốt là một dân tộc yếu. Vì vậy tôi đề nghị mở một chiến dịch để chống nạn mù chữ.\" – Hồ Chí Minh",
    "\"Lý luận phải liên hệ với thực tế. Học mà không hành thì học vô ích, hành mà không học thì hành không trôi.\" – Hồ Chí Minh",
    "\"Học tập không bao giờ là muộn. Có quyết tâm tự học thì việc gì cũng tiến bộ.\" – Hồ Chí Minh",
    "\"Tuổi trẻ là mùa xuân của xã hội. Học tập tốt, lao động tốt là thiết thực xây dựng Tổ quốc.\" – Hồ Chí Minh"
)

@Composable
private fun DailyHoChiMinhQuoteCard() {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val dailyQuote = remember {
        val cal = Calendar.getInstance()
        val daySeed = cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)
        HO_CHI_MINH_DAILY_QUOTES[daySeed % HO_CHI_MINH_DAILY_QUOTES.size]
    }
    val cardBg = if (isDark) Color(0xFF28194E) else Color(0xFFFFF8ED)
    val borderColor = if (isDark) StreakGold.copy(alpha = 0.4f) else StreakGold.copy(alpha = 0.65f)
    val badgeBg = if (isDark) TextbookCrimson else TextbookCrimson
    val textColor = if (isDark) Color(0xFFFFF5E1) else TextbookIndigo

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_daily_quote_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = badgeBg
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatQuote,
                            contentDescription = null,
                            tint = StreakGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "LỜI BÁC DẠY MỖI NGÀY",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
            Text(
                text = dailyQuote,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium
                ),
                color = textColor
            )
        }
    }
}
