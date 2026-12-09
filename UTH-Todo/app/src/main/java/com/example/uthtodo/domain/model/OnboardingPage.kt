package com.example.uthtodo.domain.model

/** Một trang giới thiệu ở màn Onboarding. */
data class OnboardingPage(
    val title: String,
    val description: String,
    val illustration: Illustration,
    val buttonText: String,
) {
    enum class Illustration { CHECKLIST, CATEGORIES, REMINDER }

    companion object {
        val pages = listOf(
            OnboardingPage(
                "Mọi việc, gọn trong một chỗ",
                "Ghi lại bài tập, việc nhà, lịch hẹn. Không còn quên việc nào.",
                Illustration.CHECKLIST, "Tiếp tục"
            ),
            OnboardingPage(
                "Chia theo Học tập và Cuộc sống",
                "Mỗi việc có nhóm riêng, nhìn là biết hôm nay cần lo gì.",
                Illustration.CATEGORIES, "Tiếp tục"
            ),
            OnboardingPage(
                "Nhắc đúng lúc",
                "Bật thông báo để UTH Todo nhắc bạn trước hạn chót.",
                Illustration.REMINDER, "Bắt đầu ngay"
            ),
        )
    }
}
