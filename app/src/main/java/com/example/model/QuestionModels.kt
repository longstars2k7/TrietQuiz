package com.example.model

enum class PhilosophyTopic(
    val id: Int,
    val shortTitle: String,
    val fullTitle: String,
    val subtitle: String
) {
    ALL(
        id = 0,
        shortTitle = "Tất cả",
        fullTitle = "Toàn bộ chương trình",
        subtitle = "Tổng hợp đủ 300 câu ôn thi"
    ),
    BASICS(
        id = 1,
        shortTitle = "Chương I",
        fullTitle = "Ôn luyện Chương I",
        subtitle = "Khái luận về Triết học & Triết học Mác - Lênin"
    ),
    DIALECTICS(
        id = 2,
        shortTitle = "Chương II",
        fullTitle = "Ôn luyện Chương II",
        subtitle = "Chủ nghĩa duy vật biện chứng"
    ),
    HISTORICAL(
        id = 3,
        shortTitle = "Chương III",
        fullTitle = "Ôn luyện Chương III",
        subtitle = "Chủ nghĩa duy vật lịch sử"
    );

    companion object {
        fun fromId(id: Int): PhilosophyTopic = entries.firstOrNull { it.id == id } ?: ALL
    }
}

enum class ChapterUnit(
    val id: Int,
    val chapterId: Int,
    val title: String,
    val shortSubtitle: String
) {
    CH1_BASICS(
        id = 1,
        chapterId = 1,
        title = "Chương I: Triết học và vấn đề cơ bản của triết học",
        shortSubtitle = "Khái niệm, nguồn gốc, bản thể luận, nhận thức luận & các trường phái"
    ),
    CH1_BIRTH(
        id = 2,
        chapterId = 1,
        title = "Chương I: Sự ra đời và phát triển của triết học Mác",
        shortSubtitle = "Điều kiện lịch sử, nguồn gốc lý luận, tiền đề KHTN & bước ngoặt"
    ),
    CH1_LENIN_ROLE(
        id = 3,
        chapterId = 1,
        title = "Chương I: Giai đoạn V.I.Lênin, Đối tượng, Chức năng & Vai trò",
        shortSubtitle = "Đối tượng nghiên cứu, thế giới quan duy vật & phương pháp luận"
    ),
    CH2_MATTER_CONSCIOUSNESS(
        id = 4,
        chapterId = 2,
        title = "Chương II: Vật chất và Ý thức (Phần I)",
        shortSubtitle = "Định nghĩa vật chất của Lênin, vận động, nguồn gốc & bản chất ý thức"
    ),
    CH2_DIALECTICS(
        id = 5,
        chapterId = 2,
        title = "Chương II: Phép biện chứng duy vật (Phần II)",
        shortSubtitle = "2 nguyên lý, 3 quy luật cơ bản & 6 cặp phạm trù phép biện chứng"
    ),
    CH2_EPISTEMOLOGY(
        id = 6,
        chapterId = 2,
        title = "Chương II: Lý luận nhận thức (Phần III)",
        shortSubtitle = "Thực tiễn, các giai đoạn nhận thức & chân lý khách quan"
    ),
    CH3_PART_1_2(
        id = 7,
        chapterId = 3,
        title = "CHƯƠNG 3: CHỦ NGHĨA DUY VẬT LỊCH SỬ (PHẦN I & II)",
        shortSubtitle = "Hình thái KT-XH, LLSX–QHSX, CSHT–KTTT, Giai cấp & Dân tộc"
    ),
    CH3_PART_3_4(
        id = 8,
        chapterId = 3,
        title = "CHƯƠNG 3: CHỦ NGHĨA DUY VẬT LỊCH SỬ (PHẦN III & IV)",
        shortSubtitle = "Nhà nước, Cách mạng xã hội, Tồn tại xã hội & Ý thức xã hội"
    ),
    CH3_PART_5_SYNTHESIS(
        id = 9,
        chapterId = 3,
        title = "CHƯƠNG 3: CHỦ NGHĨA DUY VẬT LỊCH SỬ (TỔNG HỢP & PHẦN V)",
        shortSubtitle = "Triết học về con người, quần chúng nhân dân & vận dụng thực tiễn VN"
    );

    companion object {
        private val CH1_BASICS_IDS = setOf(
            5, 12, 20, 31, 42, 46, 54, 69, 74, 82, 87, 94, 125, 131, 135, 151, 184, 194, 233, 248, 281, 285, 289
        )
        private val CH1_BIRTH_IDS = setOf(35, 58, 73, 108, 109, 255)
        private val CH1_LENIN_ROLE_IDS = setOf(61, 127, 226)

        private val CH2_MATTER_IDS = setOf(
            1, 24, 28, 39, 50, 70, 89, 97, 104, 106, 117, 122, 129, 136, 144, 171, 176, 178, 185, 186,
            192, 206, 211, 227, 231, 238, 239, 240, 250, 260, 266, 268, 271, 275, 283, 296
        )
        private val CH2_EPISTEMOLOGY_IDS = setOf(
            4, 19, 41, 44, 62, 92, 101, 103, 114, 154, 209, 214, 270, 300
        )

        private val CH3_PART_3_4_IDS = setOf(
            6, 29, 32, 33, 38, 65, 84, 88, 91, 96, 99, 105, 120, 121, 126, 128, 132, 138, 143, 149,
            161, 172, 174, 187, 200, 216, 220, 222, 245, 249, 253, 267, 290
        )
        private val CH3_PART_5_SYNTHESIS_IDS = setOf(
            3, 9, 16, 18, 21, 23, 43, 47, 48, 51, 67, 68, 72, 77, 81, 86, 93, 95, 112, 113, 134, 146,
            152, 153, 155, 156, 163, 168, 191, 193, 196, 197, 198, 202, 204, 208, 212, 215, 225, 230,
            235, 237, 258, 259, 263, 269, 287, 292, 294
        )

        fun fromId(id: Int): ChapterUnit? = entries.firstOrNull { it.id == id }

        fun unitsForChapter(chapterId: Int): List<ChapterUnit> =
            entries.filter { it.chapterId == chapterId }

        fun unitForQuestion(question: Question): ChapterUnit {
            return when (question.topic) {
                1 -> when (question.id) {
                    in CH1_LENIN_ROLE_IDS -> CH1_LENIN_ROLE
                    in CH1_BIRTH_IDS -> CH1_BIRTH
                    in CH1_BASICS_IDS -> CH1_BASICS
                    else -> CH1_BASICS
                }
                2 -> when (question.id) {
                    in CH2_EPISTEMOLOGY_IDS -> CH2_EPISTEMOLOGY
                    in CH2_MATTER_IDS -> CH2_MATTER_CONSCIOUSNESS
                    else -> CH2_DIALECTICS
                }
                else -> when (question.id) {
                    in CH3_PART_5_SYNTHESIS_IDS -> CH3_PART_5_SYNTHESIS
                    in CH3_PART_3_4_IDS -> CH3_PART_3_4
                    else -> CH3_PART_1_2
                }
            }
        }
    }
}

data class Question(
    val id: Int,
    val topic: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val hint: String,
    val explanation: String
)

enum class QuizMode(
    val title: String,
    val subtitle: String,
    val defaultQuestionCount: Int
) {
    PRACTICE(
        title = "Chế độ Thực hành",
        subtitle = "Thực hành độc lập đủ 300 câu, gỡ điểm mỗi chặng 10 câu để hiểu sâu hơn.",
        defaultQuestionCount = 300
    ),
    CORRECT_MASTERY(
        title = "Chế độ Câu đúng",
        subtitle = "Trả lời đủ 300 câu; câu sai sẽ vòng lại đến khi đúng để đạt mục tiêu",
        defaultQuestionCount = 300
    ),
    TEST_EXAM(
        title = "Chế độ Kiểm tra",
        subtitle = "16 câu ngẫu nhiên (60s/câu) trong môi trường tập trung nghiêm ngặt",
        defaultQuestionCount = 16
    ),
    RETRY_WRONG(
        title = "Chế độ Thử lại",
        subtitle = "Làm lại các câu đã sai; sai sẽ vòng lại đến khi trả lời đúng",
        defaultQuestionCount = 300
    ),
    BOOKMARKED(
        title = "Bộ Câu Đã Lưu",
        subtitle = "Ôn lại các câu trọng tâm bạn đã đánh dấu",
        defaultQuestionCount = 30
    ),
    TOPIC_PRACTICE(
        title = "Ôn Luyện Theo Chương",
        subtitle = "Luyện tập theo từng chương & đơn vị kiến thức (gỡ điểm mỗi 10 câu)",
        defaultQuestionCount = 100
    ),
    CUSTOM(
        title = "Bộ Lọc Tùy Chọn",
        subtitle = "Luyện tập theo danh sách câu đã lọc",
        defaultQuestionCount = 20
    )
}

enum class BankFilter(val label: String) {
    ALL("Tất cả"),
    UNSEEN("Chưa làm"),
    WRONG("Hay sai"),
    MASTERED("Đã thuộc"),
    BOOKMARKED("Đã lưu ★")
}

data class QuizStartConfig(
    val mode: QuizMode,
    val topicId: Int = 0,
    val chapterUnitId: Int = 0,
    val questionIds: List<Int> = emptyList(),
    val masteryTargetPercent: Int = 80,
    val sessionAttempt: Int = 1
)

data class QuizOptionDisplay(
    val originalIndex: Int,
    val label: String,
    val text: String
)

data class AnsweredRecord(
    val question: Question,
    val displayedOptions: List<QuizOptionDisplay>,
    val selectedOriginalIndex: Int?, // null = timed out or locked on leave
    val isCorrect: Boolean,
    val pointsEarned: Int,
    val wasRedeemed: Boolean = false,
    val attemptsOnQuestion: Int = 1
)

data class QuizSettings(
    val timerEnabled: Boolean = false,
    val secondsPerQuestion: Int = 25,
    val shuffleQuestions: Boolean = true,
    val shuffleOptions: Boolean = true,
    val autoShowExplanation: Boolean = true,
    val hapticFeedback: Boolean = true,
    val soundEnabled: Boolean = true,
    val themeMode: Int = 1 // 0=System, 1=Light (default), 2=Dark
)

val FACULTY_OPTIONS = listOf(
    "Khoa Du lịch",
    "Khoa Ngoại ngữ",
    "Khoa Sư phạm",
    "Khoa Công nghệ thông tin",
    "Khoa Văn hóa",
    "Khoa Môi trường",
    "Khoa Thủy sản",
    "Khoa Nghệ thuật",
    "Khoa Khoa học cơ bản",
    "Bộ môn Kinh tế - Luật"
)

data class UserProfile(
    val fullName: String = "",
    val faculty: String = "Khoa Công nghệ thông tin",
    val className: String = "DH11TT03A",
    val avatarPath: String = "",
    val isOnboarded: Boolean = false
)

data class StudyGoalState(
    val dailyTargetMinutes: Int = 30,
    val todayStudySeconds: Int = 0,
    val totalStudySeconds: Long = 0L,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val reminderSoundEnabled: Boolean = true
) {
    val dailyTargetSeconds: Int
        get() = (dailyTargetMinutes.coerceAtLeast(1)) * 60

    val progressRatio: Float
        get() = if (dailyTargetSeconds <= 0) 0f
        else (todayStudySeconds.toFloat() / dailyTargetSeconds.toFloat()).coerceIn(0f, 1f)

    val isGoalCompletedToday: Boolean
        get() = todayStudySeconds >= dailyTargetSeconds
}
