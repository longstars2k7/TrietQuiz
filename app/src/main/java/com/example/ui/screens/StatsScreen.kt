package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.QuizSessionEntity
import com.example.data.repository.QuizRepository
import com.example.model.AnsweredRecord
import com.example.model.PhilosophyTopic
import com.example.model.StudyGoalState
import com.example.notification.StudyReminderScheduler
import com.example.ui.components.MasteryRingCanvas
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.CorrectEmeraldDark
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OptionAColor
import com.example.ui.theme.OptionBColor
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakGold
import com.example.ui.theme.StreakGoldDark
import com.example.ui.theme.TextbookCrimson
import com.example.ui.theme.TextbookIndigo
import com.example.ui.theme.TextbookLavenderSoft
import com.example.ui.theme.WaygroundViolet
import com.example.ui.theme.WrongCrimson
import com.example.viewmodel.HomeDashboardUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    state: HomeDashboardUiState,
    studyGoal: StudyGoalState,
    onSaveStudyGoal: (dailyMinutes: Int, reminderEnabled: Boolean, hour: Int, minute: Int, soundEnabled: Boolean) -> Unit,
    onSendTestNotification: (dailyMinutes: Int, withSound: Boolean) -> Boolean,
    modifier: Modifier = Modifier
) {
    val masteryRatio = if (state.totalQuestions > 0) {
        state.masteredCount.toFloat() / state.totalQuestions.toFloat()
    } else 0f

    var selectedSession by remember { mutableStateOf<QuizSessionEntity?>(null) }
    var showStudyGoalDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Tiến độ ôn tập",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Overall Mastery Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(18.dp)
                    ) {
                        MasteryRingCanvas(
                            progress = masteryRatio,
                            ringColor = CorrectEmerald,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeWidth = 10.dp,
                            modifier = Modifier.size(96.dp),
                            centerContent = {
                                Text(
                                    text = "${(masteryRatio * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "hoàn thành",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )

                        Spacer(modifier = Modifier.width(18.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Đã thuộc ${state.masteredCount}/${state.totalQuestions} câu",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Đã tiếp cận ${state.attemptedCount}/${state.totalQuestions} câu hỏi trong bộ đề.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Tỷ lệ chính xác tổng thể: ${state.overallAccuracyPercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Clickable Study Goal Card (opens configuration UI when tapped)
            item {
                StudyGoalSummaryCard(
                    studyGoal = studyGoal,
                    onClick = { showStudyGoalDialog = true }
                )
            }

            // 2x2 KPI Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiTile(
                            label = "Tổng điểm XP",
                            value = "${state.gamification.totalXp}",
                            icon = Icons.Rounded.Stars,
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        KpiTile(
                            label = "Chuỗi đúng kỷ lục",
                            value = "${state.gamification.bestStreakAllTime}",
                            icon = Icons.Rounded.EmojiEvents,
                            accent = StreakGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiTile(
                            label = "Chuỗi ngày học",
                            value = "${state.gamification.dailyStreak} ngày",
                            icon = Icons.Rounded.LocalFireDepartment,
                            accent = StreakFlame,
                            modifier = Modifier.weight(1f)
                        )
                        KpiTile(
                            label = "Số bài đã làm",
                            value = "${state.recentSessions.size}",
                            icon = Icons.Rounded.Verified,
                            accent = CorrectEmerald,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Chapter Mastery Breakdown (3 Main Chapters only)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Mức độ thành thạo theo Chương",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        state.topicStats.forEach { stat ->
                            val ratio = if (stat.totalCount > 0) {
                                stat.masteredCount.toFloat() / stat.totalCount.toFloat()
                            } else 0f
                            val accent = when (stat.topic) {
                                PhilosophyTopic.BASICS -> OptionAColor
                                PhilosophyTopic.DIALECTICS -> MaterialTheme.colorScheme.primary
                                PhilosophyTopic.HISTORICAL -> OptionBColor
                                PhilosophyTopic.ALL -> MaterialTheme.colorScheme.primary
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stat.topic.fullTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = accent.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "${stat.masteredCount}/${stat.totalCount} câu",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = accent,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            // Session History Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lịch sử các lượt thi gần đây",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (state.recentSessions.isNotEmpty()) {
                        Text(
                            text = "Chạm để xem chi tiết",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Session Performance Chart
            if (state.recentSessions.isNotEmpty()) {
                item {
                    SessionPerformanceChartCard(sessions = state.recentSessions)
                }
            }

            if (state.recentSessions.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Chưa có lượt làm bài nào",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Hoàn thành các chế độ ôn tập hoặc kiểm tra để xem biểu đồ và chi tiết kết quả tại đây!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(state.recentSessions, key = { it.id }) { session ->
                    SessionHistoryCard(
                        session = session,
                        onClick = { selectedSession = session }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    selectedSession?.let { session ->
        SessionDetailDialog(
            session = session,
            records = remember(session.id, session.detailsJson, state.questionsById) {
                QuizRepository.parseSessionRecords(session.detailsJson, state.questionsById)
            },
            onDismiss = { selectedSession = null }
        )
    }

    if (showStudyGoalDialog) {
        StudyGoalSetupDialog(
            studyGoal = studyGoal,
            onDismiss = { showStudyGoalDialog = false },
            onSave = { minutes, reminderOn, hour, minute, soundOn ->
                onSaveStudyGoal(minutes, reminderOn, hour, minute, soundOn)
                showStudyGoalDialog = false
            },
            onSendTestNotification = onSendTestNotification
        )
    }
}

@Composable
private fun StudyGoalSummaryCard(
    studyGoal: StudyGoalState,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val progressColor = if (studyGoal.isGoalCompletedToday) {
        if (isDark) CorrectEmerald else CorrectEmeraldDark
    } else {
        MaterialTheme.colorScheme.primary
    }
    val pct = (studyGoal.progressRatio * 100f).toInt()
    val reminderSummary = if (studyGoal.reminderEnabled) {
        val timeStr = String.format(Locale.getDefault(), "%02d:%02d", studyGoal.reminderHour, studyGoal.reminderMinute)
        val soundStr = if (studyGoal.reminderSoundEnabled) "Có âm thanh" else "Im lặng"
        "Nhắc học hằng ngày: $timeStr ($soundStr)"
    } else {
        "Nhắc học hằng ngày: Đang tắt • Chạm để thiết lập"
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("study_goal_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(progressColor.copy(alpha = 0.15f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = "Mục tiêu học tập",
                        tint = progressColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mục tiêu học tập",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (studyGoal.isGoalCompletedToday) {
                            "Đã hoàn thành mục tiêu hôm nay!"
                        } else {
                            "Tối thiểu ${studyGoal.dailyTargetMinutes} phút mỗi ngày"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (studyGoal.isGoalCompletedToday) progressColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Thiết lập",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hôm nay: ${formatStudyDuration(studyGoal.todayStudySeconds)} / ${studyGoal.dailyTargetMinutes} phút",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = progressColor
                )
            }

            LinearProgressIndicator(
                progress = { studyGoal.progressRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(CircleShape),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Chỉ tính thời gian khi học ở Đấu trường Ôn luyện hoặc Ngân hàng 300 câu",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = if (studyGoal.reminderEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = reminderSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (studyGoal.reminderEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StudyGoalSetupDialog(
    studyGoal: StudyGoalState,
    onDismiss: () -> Unit,
    onSave: (dailyMinutes: Int, reminderEnabled: Boolean, hour: Int, minute: Int, soundEnabled: Boolean) -> Unit,
    onSendTestNotification: (dailyMinutes: Int, withSound: Boolean) -> Boolean
) {
    val context = LocalContext.current
    var draftMinutes by remember(studyGoal.dailyTargetMinutes) { mutableIntStateOf(studyGoal.dailyTargetMinutes) }
    var draftReminderEnabled by remember(studyGoal.reminderEnabled) { mutableStateOf(studyGoal.reminderEnabled) }
    var draftHour by remember(studyGoal.reminderHour) { mutableIntStateOf(studyGoal.reminderHour) }
    var draftMinute by remember(studyGoal.reminderMinute) { mutableIntStateOf(studyGoal.reminderMinute) }
    var draftSoundEnabled by remember(studyGoal.reminderSoundEnabled) { mutableStateOf(studyGoal.reminderSoundEnabled) }
    var testFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var pendingActionAfterPermission by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingActionAfterPermission
        pendingActionAfterPermission = null
        if (granted) {
            when (action) {
                "enable_reminder" -> draftReminderEnabled = true
                "send_test" -> {
                    val sent = onSendTestNotification(draftMinutes, draftSoundEnabled)
                    testFeedback = sent to if (sent) {
                        if (draftSoundEnabled) {
                            "Đã gửi thông báo nhắc học kèm âm thanh!"
                        } else {
                            "Đã gửi thông báo nhắc học (im lặng)!"
                        }
                    } else {
                        "Không thể gửi thông báo trên thiết bị này."
                    }
                }
            }
        } else {
            if (action == "enable_reminder") {
                draftReminderEnabled = false
            }
            testFeedback = false to "Vui lòng cấp quyền Thông báo trong Cài đặt để nhận nhắc học."
        }
    }

    val presetMinutes = listOf(30, 60, 90, 120)
    if (!presetMinutes.contains(draftMinutes)) {
        draftMinutes = 30
    }
    val presetTimes = listOf(7 to 30, 12 to 30, 20 to 0, 21 to 30)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 620.dp)
                .testTag("study_goal_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Thiết lập mục tiêu học tập",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Thời lượng tối thiểu mỗi ngày & thông báo nhắc học",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Đóng"
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                // Scrollable configuration content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Thời lượng học tối thiểu mỗi ngày
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Thời lượng học tối thiểu mỗi ngày",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                OutlinedIconButton(
                                    onClick = {
                                        val idx = presetMinutes.indexOf(draftMinutes).takeIf { it >= 0 } ?: 1
                                        draftMinutes = presetMinutes[(idx - 1).coerceAtLeast(0)]
                                    },
                                    enabled = draftMinutes > presetMinutes.first(),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("goal_minutes_decrease")
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Giảm thời lượng")
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$draftMinutes phút",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Hôm nay đã học: ${formatStudyDuration(studyGoal.todayStudySeconds)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                OutlinedIconButton(
                                    onClick = {
                                        val idx = presetMinutes.indexOf(draftMinutes).takeIf { it >= 0 } ?: 0
                                        draftMinutes = presetMinutes[(idx + 1).coerceAtMost(presetMinutes.size - 1)]
                                    },
                                    enabled = draftMinutes < presetMinutes.last(),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("goal_minutes_increase")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Tăng thời lượng")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presetMinutes.forEach { mins ->
                                FilterChip(
                                    selected = draftMinutes == mins,
                                    onClick = { draftMinutes = mins },
                                    label = { Text("$mins phút") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }

                        Text(
                            text = "Lưu ý: Thời gian chỉ được tính khi bạn làm các chế độ ở Đấu trường Ôn luyện hoặc học tại Ngân hàng 300 câu (mở ứng dụng không tính thời gian học).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                    // 2. Nhắc học hằng ngày & Giờ nhắc học
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Thông báo nhắc học hằng ngày",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tự động gửi thông báo nhắc ôn tập đúng khung giờ bạn chọn",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = draftReminderEnabled,
                                onCheckedChange = { wantEnable ->
                                    if (!wantEnable) {
                                        draftReminderEnabled = false
                                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !StudyReminderScheduler.hasNotificationPermission(context)
                                    ) {
                                        pendingActionAfterPermission = "enable_reminder"
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        draftReminderEnabled = true
                                    }
                                },
                                modifier = Modifier.testTag("goal_reminder_switch")
                            )
                        }

                        // Time picker controls
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Khung giờ nhắc học",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Hour stepper
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        OutlinedIconButton(
                                            onClick = { draftHour = (draftHour + 1) % 24 },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Tăng giờ")
                                        }
                                        Text(
                                            text = String.format(Locale.getDefault(), "%02d", draftHour),
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                        OutlinedIconButton(
                                            onClick = { draftHour = (draftHour + 23) % 24 },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Giảm giờ")
                                        }
                                    }

                                    Text(
                                        text = ":",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )

                                    // Minute stepper (step 5m)
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        OutlinedIconButton(
                                            onClick = { draftMinute = (draftMinute + 5) % 60 },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Tăng 5 phút")
                                        }
                                        Text(
                                            text = String.format(Locale.getDefault(), "%02d", draftMinute),
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                        OutlinedIconButton(
                                            onClick = { draftMinute = (draftMinute + 55) % 60 },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Giảm 5 phút")
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    presetTimes.forEach { (h, m) ->
                                        val label = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                                        FilterChip(
                                            selected = draftHour == h && draftMinute == m,
                                            onClick = {
                                                draftHour = h
                                                draftMinute = m
                                            },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }
                        }

                        // Notification Sound Switch
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Âm thanh thông báo nhắc học",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Phát tiếng chuông nhắc nhở khi thông báo xuất hiện",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = draftSoundEnabled,
                                onCheckedChange = { draftSoundEnabled = it },
                                modifier = Modifier.testTag("goal_reminder_sound_switch")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                    // 3. Gửi thử thông báo nhắc học ngay
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !StudyReminderScheduler.hasNotificationPermission(context)
                                ) {
                                    pendingActionAfterPermission = "send_test"
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val sent = onSendTestNotification(draftMinutes, draftSoundEnabled)
                                    testFeedback = sent to if (sent) {
                                        if (draftSoundEnabled) {
                                            "Đã gửi thông báo nhắc học kèm âm thanh!"
                                        } else {
                                            "Đã gửi thông báo nhắc học (im lặng)!"
                                        }
                                    } else {
                                        "Không thể gửi thông báo trên thiết bị này."
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("test_study_notification_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Gửi thử thông báo nhắc học ngay",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        testFeedback?.let { (success, msg) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (success) CorrectEmerald else WrongCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (success) CorrectEmerald else WrongCrimson
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                // Footer Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Đóng")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                draftMinutes,
                                draftReminderEnabled,
                                draftHour,
                                draftMinute,
                                draftSoundEnabled
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("save_study_goal_button")
                    ) {
                        Text("Lưu mục tiêu")
                    }
                }
            }
        }
    }
}

private fun formatStudyDuration(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return if (mins > 0) {
        String.format(Locale.getDefault(), "%d phút %02ds", mins, secs)
    } else {
        "${secs}s"
    }
}

@Composable
private fun SessionPerformanceChartCard(
    sessions: List<QuizSessionEntity>
) {
    // Show up to the 10 most recent sessions in chronological order (oldest -> newest)
    val chartSessions = remember(sessions) { sessions.take(10).reversed() }
    val accuracies = remember(chartSessions) {
        chartSessions.map { s ->
            if (s.totalQuestions > 0) ((s.correctAnswers * 100f) / s.totalQuestions).toInt().coerceIn(0, 100)
            else 0
        }
    }
    val avgAccuracy = if (accuracies.isNotEmpty()) accuracies.average().toInt() else 0
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val lineColor = if (isDark) StreakGold else TextbookIndigo

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_sessions_chart")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoGraph,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Biểu đồ các lượt đã làm",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${chartSessions.size} lượt gần nhất (tỉ lệ % câu đúng)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "TB $avgAccuracy%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Percentage labels row above bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                accuracies.forEach { pct ->
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = when {
                            pct >= 70 -> if (isDark) CorrectEmerald else CorrectEmeraldDark
                            pct >= 45 -> if (isDark) StreakGold else StreakGoldDark
                            else -> if (isDark) WrongCrimson else TextbookCrimson
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Canvas Bar + Trend Line Chart
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                val w = size.width
                val h = size.height
                val topPad = 8.dp.toPx()
                val bottomPad = 6.dp.toPx()
                val chartH = (h - topPad - bottomPad).coerceAtLeast(10f)

                // Horizontal reference lines (100%, 50%, 0%)
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                listOf(0f, 0.5f, 1f).forEach { level ->
                    val y = topPad + chartH * (1f - level)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = if (level == 0f) null else dashEffect
                    )
                }

                val count = accuracies.size.coerceAtLeast(1)
                val slotW = w / count.toFloat()
                val barW = (slotW * 0.44f).coerceIn(10.dp.toPx(), 30.dp.toPx())
                val trendPoints = mutableListOf<Offset>()

                accuracies.forEachIndexed { idx, pct ->
                    val centerX = slotW * (idx + 0.5f)
                    val ratio = (pct / 100f).coerceIn(0.04f, 1f)
                    val barH = chartH * ratio
                    val topY = topPad + (chartH - barH)
                    val barColor = when {
                        pct >= 70 -> if (isDark) CorrectEmerald else CorrectEmeraldDark
                        pct >= 45 -> if (isDark) StreakGold else StreakGoldDark
                        else -> if (isDark) WrongCrimson else TextbookCrimson
                    }

                    drawRoundRect(
                        color = barColor.copy(alpha = 0.84f),
                        topLeft = Offset(centerX - barW / 2f, topY),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    trendPoints.add(Offset(centerX, topY))
                }

                if (trendPoints.size >= 2) {
                    val path = Path().apply {
                        moveTo(trendPoints.first().x, trendPoints.first().y)
                        for (i in 1 until trendPoints.size) {
                            lineTo(trendPoints[i].x, trendPoints[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                trendPoints.forEach { pt ->
                    drawCircle(
                        color = Color.White,
                        radius = 4.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = lineColor,
                        radius = 2.6.dp.toPx(),
                        center = pt
                    )
                }
            }

            // Attempt labels underneath
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                chartSessions.forEachIndexed { idx, s ->
                    val shortTag = when {
                        s.modeName.contains("Kiểm tra", ignoreCase = true) -> "KT"
                        s.modeName.contains("Thực hành", ignoreCase = true) -> "TH"
                        s.modeName.contains("Câu đúng", ignoreCase = true) -> "CĐ"
                        s.modeName.contains("Thử lại", ignoreCase = true) -> "TL"
                        s.modeName.contains("Chuyên Đề", ignoreCase = true) -> "CĐề"
                        else -> "L${idx + 1}"
                    }
                    Text(
                        text = "$shortTag#${idx + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.15f))
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SessionHistoryCard(
    session: QuizSessionEntity,
    onClick: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
    val dateStr = formatter.format(Date(session.completedAt))
    val accuracy = if (session.totalQuestions > 0) {
        (session.correctAnswers * 100f / session.totalQuestions).toInt()
    } else 0
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val badgeColor = when {
        accuracy >= 70 -> if (isDark) CorrectEmerald else CorrectEmeraldDark
        accuracy >= 45 -> if (isDark) StreakGold else StreakGoldDark
        else -> if (isDark) WrongCrimson else TextbookCrimson
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("session_history_card_${session.id}")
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
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.15f))
            ) {
                Text(
                    text = "$accuracy%",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                    color = badgeColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.modeName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${session.correctAnswers}/${session.totalQuestions} câu đúng • Chuỗi ${session.maxStreak} • ${session.durationSeconds}s • $dateStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Xem chi tiết lượt làm",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SessionDetailDialog(
    session: QuizSessionEntity,
    records: List<AnsweredRecord>,
    onDismiss: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val dateStr = formatter.format(Date(session.completedAt))
    val accuracy = if (session.totalQuestions > 0) {
        (session.correctAnswers * 100f / session.totalQuestions).toInt()
    } else 0
    val wrongCount = records.count { !it.isCorrect }
    var showOnlyWrong by remember { mutableStateOf(false) }
    val displayed = if (showOnlyWrong) records.filter { !it.isCorrect } else records
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f)
                .widthIn(max = 760.dp)
                .testTag("session_detail_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.modeName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$dateStr • ${session.durationSeconds}s • Chuỗi tối đa ${session.maxStreak}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Đóng")
                        }
                    }
                }

                // Summary Strip + Filter Chips
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "$accuracy%",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Chính xác",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CorrectEmerald.copy(alpha = 0.14f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${session.correctAnswers}/${session.totalQuestions}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isDark) CorrectEmerald else CorrectEmeraldDark
                                )
                                Text(
                                    text = "Câu đúng",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (records.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !showOnlyWrong,
                                onClick = { showOnlyWrong = false },
                                label = { Text("Tất cả (${records.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                            if (wrongCount > 0) {
                                FilterChip(
                                    selected = showOnlyWrong,
                                    onClick = { showOnlyWrong = true },
                                    label = { Text("Câu sai ($wrongCount)") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = WrongCrimson,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                // Detailed Questions List
                if (records.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Lượt làm này chưa có dữ liệu chi tiết từng câu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(displayed, key = { "${it.question.id}_${it.attemptsOnQuestion}_${it.selectedOriginalIndex}" }) { rec ->
                            SessionQuestionDetailCard(record = rec, isDark = isDark)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionQuestionDetailCard(record: AnsweredRecord, isDark: Boolean) {
    val q = record.question
    val correctColor = if (isDark) CorrectEmerald else CorrectEmeraldDark
    val wrongColor = if (isDark) WrongCrimson else TextbookCrimson
    val borderColor = if (record.isCorrect) correctColor.copy(alpha = 0.55f) else wrongColor.copy(alpha = 0.55f)
    val correctText = q.options.getOrElse(q.correctIndex) { "" }
    val selectedText = record.selectedOriginalIndex?.let { q.options.getOrNull(it) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Câu ${q.id}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isDark) StreakGold else TextbookIndigo
                )
                Text(
                    text = when {
                        record.wasRedeemed -> "Đã gỡ điểm"
                        record.isCorrect && record.attemptsOnQuestion > 1 -> "Đúng sau ${record.attemptsOnQuestion} lần"
                        record.isCorrect -> "Đúng"
                        selectedText == null -> "Chưa chọn / Hết giờ"
                        else -> "Sai"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (record.isCorrect) correctColor else wrongColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = q.question,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (!record.isCorrect && selectedText != null) {
                Text(
                    text = "Bạn chọn: $selectedText",
                    style = MaterialTheme.typography.bodySmall,
                    color = wrongColor
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = "Đáp án đúng: $correctText",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = correctColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isDark) Color.Black.copy(alpha = 0.24f) else TextbookLavenderSoft.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Giải thích: ${q.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}
