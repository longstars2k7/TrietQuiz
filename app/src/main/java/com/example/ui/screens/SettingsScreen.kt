package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.model.QuizSettings
import com.example.model.UserProfile
import com.example.ui.components.FacultyDropdownSelector
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.TextbookCrimson
import com.example.ui.theme.WrongCrimson
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(
    settings: QuizSettings,
    profile: UserProfile,
    onPickAvatar: (Uri) -> Unit,
    onClearAvatar: () -> Unit,
    onSaveProfile: (fullName: String, faculty: String, className: String) -> Unit,
    onToggleTimer: (Boolean) -> Unit,
    onSelectSeconds: (Int) -> Unit,
    onToggleShuffleQuestions: (Boolean) -> Unit,
    onToggleShuffle: (Boolean) -> Unit,
    onToggleAutoExplanation: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onSelectThemeMode: (Int) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by remember { mutableStateOf(false) }
    var showAvatarActionDialog by remember { mutableStateOf(false) }
    var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var faculty by remember(profile.faculty) {
        mutableStateOf(
            if (profile.faculty == "Công nghệ thông tin") "Khoa Công nghệ thông tin"
            else profile.faculty.ifBlank { "Khoa Công nghệ thông tin" }
        )
    }
    var className by remember(profile.className) {
        mutableStateOf(profile.className.ifBlank { "DH11TT03A" })
    }
    var profileSavedBanner by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickAvatar(uri)
        }
    }

    LaunchedEffect(profileSavedBanner) {
        if (profileSavedBanner) {
            delay(2200L)
            profileSavedBanner = false
        }
    }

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
                    text = "Cài đặt ôn tập",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Personal Profile Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_profile_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Thông tin cá nhân",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                contentAlignment = Alignment.BottomEnd,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        if (profile.avatarPath.isBlank()) {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        } else {
                                            showAvatarActionDialog = true
                                        }
                                    }
                                    .testTag("settings_avatar_picker")
                            ) {
                                UserAvatar(
                                    avatarPath = profile.avatarPath,
                                    fullName = fullName,
                                    size = 86.dp
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.AddAPhoto,
                                            contentDescription = "Chạm để đổi hoặc xóa ảnh đại diện",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = if (profile.avatarPath.isBlank()) {
                                    "Chạm vào khung ảnh để chọn ảnh đại diện"
                                } else {
                                    "Chạm vào ảnh đại diện để đổi hoặc xóa"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                if (nameError && it.isNotBlank()) nameError = false
                            },
                            label = { Text("Họ và tên") },
                            placeholder = { Text("VD: Nguyễn Văn A") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            isError = nameError && fullName.isBlank(),
                            supportingText = if (nameError && fullName.isBlank()) {
                                { Text("Vui lòng nhập họ và tên") }
                            } else null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_name_input")
                        )

                        FacultyDropdownSelector(
                            selectedFaculty = faculty,
                            onFacultySelected = { faculty = it },
                            testTag = "settings_faculty_dropdown"
                        )

                        OutlinedTextField(
                            value = className,
                            onValueChange = { className = it },
                            label = { Text("Lớp") },
                            placeholder = { Text("VD: DH11TT03A") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Class, contentDescription = null)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_class_input")
                        )

                        Button(
                            onClick = {
                                if (fullName.isBlank()) {
                                    nameError = true
                                } else {
                                    onSaveProfile(
                                        fullName.trim(),
                                        faculty.trim(),
                                        className.trim().ifBlank { "DH11TT03A" }
                                    )
                                    profileSavedBanner = true
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_save_profile_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Lưu thông tin cá nhân")
                        }

                        if (profileSavedBanner) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = CorrectEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Đã lưu thông tin cá nhân",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CorrectEmerald
                                )
                            }
                        }
                    }
                }
            }

            // Quiz Behavior Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Cấu hình chế độ",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        SettingSwitchRow(
                            icon = Icons.Rounded.Timer,
                            title = "Đồng hồ đếm ngược",
                            subtitle = "Mặc định tắt; Chế độ Kiểm tra luôn dùng 60 giây/câu",
                            checked = settings.timerEnabled,
                            onCheckedChange = onToggleTimer,
                            testTag = "setting_timer_switch"
                        )

                        if (settings.timerEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Thời gian mỗi câu",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(15, 20, 25, 30, 45).forEach { sec ->
                                    FilterChip(
                                        selected = settings.secondsPerQuestion == sec,
                                        onClick = { onSelectSeconds(sec) },
                                        label = { Text("${sec}s") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    )
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        SettingSwitchRow(
                            icon = Icons.Rounded.Shuffle,
                            title = "Xáo trộn thứ tự câu hỏi",
                            subtitle = "Tự động bật cho tất cả các chế độ ôn luyện",
                            checked = true,
                            enabled = false,
                            onCheckedChange = {},
                            testTag = "setting_shuffle_questions_switch"
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        SettingSwitchRow(
                            icon = Icons.Rounded.Shuffle,
                            title = "Xáo trộn thứ tự A / B / C / D",
                            subtitle = "Tự động bật giúp ghi nhớ bản chất kiến thức",
                            checked = true,
                            enabled = false,
                            onCheckedChange = {},
                            testTag = "setting_shuffle_switch"
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        SettingSwitchRow(
                            icon = Icons.Rounded.MenuBook,
                            title = "Tự động mở giải thích",
                            subtitle = "Hiển thị phân tích triết học ngay sau khi chọn đáp án",
                            checked = settings.autoShowExplanation,
                            onCheckedChange = onToggleAutoExplanation,
                            testTag = "setting_explain_switch"
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        SettingSwitchRow(
                            icon = if (settings.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            title = "Âm thanh hiệu ứng",
                            subtitle = "Phát âm thanh Đúng / Sai khi chọn đáp án",
                            checked = settings.soundEnabled,
                            onCheckedChange = onToggleSound,
                            testTag = "setting_sound_switch"
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        SettingSwitchRow(
                            icon = Icons.Rounded.Vibration,
                            title = "Rung phản hồi xúc giác",
                            subtitle = "Rung nhẹ khi xác nhận đáp án đúng hoặc sai",
                            checked = settings.hapticFeedback,
                            onCheckedChange = onToggleHaptic,
                            testTag = "setting_haptic_switch"
                        )
                    }
                }
            }

            // Appearance Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Giao diện hiển thị",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val options = listOf(0 to "Hệ thống", 1 to "Sáng", 2 to "Tối")
                            options.forEach { (mode, label) ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { onSelectThemeMode(mode) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Data & Info Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                                val redColor = if (isDark) Color(0xFFFF6B6B) else TextbookCrimson
                                Text(
                                    text = buildAnnotatedString {
                                        append("Bộ đề ")
                                        withStyle(SpanStyle(color = redColor, fontWeight = FontWeight.ExtraBold)) {
                                            append("Triết học Mác - Lênin")
                                        }
                                        append(" (2026–2027)")
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Bao gồm đủ 300 câu hỏi trắc nghiệm có giải thích chi tiết và hoạt động hoàn toàn ngoại tuyến.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { showResetDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WrongCrimson.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WrongCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("reset_progress_button")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Đặt lại toàn bộ tiến độ ôn tập")
                        }
                    }
                }
            }

            // App Version & Developer Info Footer
            item {
                val uriHandler = LocalUriHandler.current

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_about_footer")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "Phiên bản ứng dụng: 2.5.1",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Ứng dụng nội bộ được phát triển bởi:",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Phiên bản Android: ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        try {
                                            uriHandler.openUri("https://www.facebook.com/longstars2k7")
                                        } catch (_: Exception) {}
                                    }
                                    .testTag("author_android_longpn")
                            ) {
                                Text(
                                    text = "@longpn",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Phiên bản iOS: ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        try {
                                            uriHandler.openUri("https://www.facebook.com/vudatz")
                                        } catch (_: Exception) {}
                                    }
                                    .testTag("author_ios_vudatz")
                            ) {
                                Text(
                                    text = "@vudatz",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Khoa Công nghệ thông tin - Trường Đại học Hạ Long",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    if (showAvatarActionDialog) {
        AlertDialog(
            onDismissRequest = { showAvatarActionDialog = false },
            title = { Text("Ảnh đại diện") },
            text = { Text("Bạn muốn thay đổi sang ảnh mới hay xóa ảnh đại diện hiện tại?") },
            confirmButton = {
                Button(
                    onClick = {
                        showAvatarActionDialog = false
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Text("Đổi ảnh mới")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            showAvatarActionDialog = false
                            onClearAvatar()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = WrongCrimson)
                    ) {
                        Text("Xóa ảnh")
                    }
                    TextButton(onClick = { showAvatarActionDialog = false }) {
                        Text("Hủy")
                    }
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Xóa toàn bộ tiến độ?") },
            text = {
                Text("Điểm XP, chuỗi ngày học, lịch sử thi thử, danh sách câu sai và câu đã lưu sẽ được đặt lại về ban đầu.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WrongCrimson)
                ) {
                    Text("Xóa tiến độ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.56f)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
