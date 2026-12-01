package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.UserProfile
import com.example.ui.components.FacultyDropdownSelector
import com.example.ui.components.UserAvatar
import com.example.ui.theme.TextbookCrimson
import com.example.ui.theme.TextbookIndigo
import com.example.ui.theme.TextbookLavender
import com.example.ui.theme.TextbookLavenderSoft
import com.example.ui.theme.WrongCrimson

@Composable
fun SplashOpeningScreen(modifier: Modifier = Modifier) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bgBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF170B3B), Color(0xFF2B1566), Color(0xFF13092F)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFDCD0F2), Color(0xFFFFFFFF), Color(0xFFCBBBE8)))
    }
    val titleRed = if (isDark) Color(0xFFFF6B6B) else TextbookCrimson
    val indigoText = if (isDark) Color(0xFFEAE2FC) else TextbookIndigo
    val ribbonBg = if (isDark) TextbookLavender.copy(alpha = 0.25f) else TextbookLavender

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .drawBehind {
                val wave1 = Path().apply {
                    moveTo(0f, size.height * 0.78f)
                    quadraticTo(size.width * 0.38f, size.height * 0.68f, size.width, size.height * 0.84f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(wave1, TextbookLavender.copy(alpha = if (isDark) 0.14f else 0.45f))

                val wave2 = Path().apply {
                    moveTo(0f, size.height * 0.88f)
                    quadraticTo(size.width * 0.52f, size.height * 0.96f, size.width, size.height * 0.76f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(wave2, TextbookIndigo.copy(alpha = if (isDark) 0.24f else 0.12f))
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.widthIn(max = 460.dp)
        ) {
            Text(
                text = "BỘ GIÁO DỤC VÀ ĐÀO TẠO",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = indigoText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = CircleShape,
                color = indigoText.copy(alpha = 0.10f),
                border = BorderStroke(1.5.dp, TextbookLavender),
                modifier = Modifier.size(84.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = "Biểu tượng Giáo trình",
                        tint = titleRed,
                        modifier = Modifier.size(42.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(topEnd = 18.dp, bottomStart = 18.dp, topStart = 4.dp, bottomEnd = 4.dp),
                color = ribbonBg
            ) {
                Text(
                    text = "GIÁO TRÌNH",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = indigoText,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Triết học Mác - Lênin",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = titleRed,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Ứng dụng ôn tập trắc nghiệm chuẩn 300 câu",
                style = MaterialTheme.typography.bodyMedium,
                color = indigoText.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(34.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(200.dp)
                    .height(6.dp)
                    .clip(CircleShape),
                color = titleRed,
                trackColor = if (isDark) Color.White.copy(alpha = 0.18f) else TextbookLavenderSoft,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Đang mở ứng dụng...",
                style = MaterialTheme.typography.labelLarge,
                color = indigoText.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun FirstTimeOnboardingScreen(
    profile: UserProfile,
    onPickAvatar: (Uri) -> Unit,
    onClearAvatar: () -> Unit,
    onCompleteOnboarding: (fullName: String, faculty: String, className: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val titleRed = if (isDark) Color(0xFFFF6B6B) else TextbookCrimson
    val indigoText = if (isDark) Color(0xFFEAE2FC) else TextbookIndigo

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
    var showValidationError by remember { mutableStateOf(false) }
    var showAvatarActionDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickAvatar(uri)
        }
    }

    val bgBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF140B2E), Color(0xFF21124B)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFECE4F8), Color(0xFFF9F7FD), Color(0xFFE2D7F4)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(topEnd = 14.dp, bottomStart = 14.dp, topStart = 4.dp, bottomEnd = 4.dp),
                color = if (isDark) TextbookLavender.copy(alpha = 0.24f) else TextbookLavender
            ) {
                Text(
                    text = "GIÁO TRÌNH CHUẨN • LẦN ĐẦU ĐĂNG NHẬP",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = indigoText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Triết học Mác - Lênin",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = titleRed,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Nhập thông tin cá nhân để cá nhân hóa lộ trình ôn tập của bạn",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, TextbookLavender.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            .testTag("onboarding_avatar_picker")
                    ) {
                        UserAvatar(
                            avatarPath = profile.avatarPath,
                            fullName = fullName,
                            size = 92.dp
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AddAPhoto,
                                    contentDescription = "Chạm vào hình tròn để thêm hoặc xóa ảnh đại diện",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = if (profile.avatarPath.isBlank()) {
                            "Chạm vào hình tròn để thêm ảnh đại diện"
                        } else {
                            "Chạm vào hình tròn để đổi hoặc xóa ảnh"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            if (showValidationError && it.isNotBlank()) {
                                showValidationError = false
                            }
                        },
                        label = { Text("Họ và tên *") },
                        placeholder = { Text("VD: Nguyễn Văn A") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Person, contentDescription = null)
                        },
                        isError = showValidationError && fullName.isBlank(),
                        supportingText = if (showValidationError && fullName.isBlank()) {
                            { Text("Vui lòng nhập họ và tên của bạn") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )

                    FacultyDropdownSelector(
                        selectedFaculty = faculty,
                        onFacultySelected = { faculty = it },
                        testTag = "onboarding_faculty_dropdown"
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
                            .testTag("onboarding_class_input")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (fullName.isBlank()) {
                                showValidationError = true
                            } else {
                                onCompleteOnboarding(
                                    fullName.trim(),
                                    faculty.trim(),
                                    className.trim().ifBlank { "DH11TT03A" }
                                )
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TextbookCrimson,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("onboarding_submit_button")
                    ) {
                        Icon(Icons.Rounded.Badge, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Lưu thông tin & Vào ứng dụng",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    }

    if (showAvatarActionDialog) {
        AlertDialog(
            onDismissRequest = { showAvatarActionDialog = false },
            title = { Text("Ảnh đại diện") },
            text = { Text("Bạn muốn đổi sang ảnh khác hay xóa ảnh đại diện hiện tại?") },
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
}
