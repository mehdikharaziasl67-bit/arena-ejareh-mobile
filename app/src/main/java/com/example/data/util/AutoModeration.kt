package com.example.data.util

enum class ModerationRiskLevel(val labelFa: String) {
    LOW("کم‌خطر"),
    MEDIUM("نیازمند بررسی"),
    HIGH("پرخطر")
}

data class ListingModerationResult(
    val riskLevel: ModerationRiskLevel,
    val score: Int,
    val flags: List<String>,
    val matchedKeywords: List<String>,
    val blockedByKeywords: Boolean,
    val eligibleForAutoApprove: Boolean
)

private val DEFAULT_BANNED_KEYWORDS = listOf(
    "سلاح", "اسلحه", "کلت", "تفنگ", "شوکر", "اسپری فلفل",
    "مواد مخدر", "گل ماریجوانا", "شیشه مخدر", "ترامادول",
    "قمار", "شرط بندی", "شرطبندی", "کازینو",
    "صیغه", "همسر موقت", "ماساژ خصوصی",
    "ارز تقلبی", "اسکناس تقلبی", "پولشویی",
    "هک حساب", "فیشینگ", "مدرک جعلی", "کارت ملی جعلی", "کلاهبرداری"
)

private fun normalizePersianText(raw: String): String {
    return toLatinDigits(raw.lowercase())
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .replace('\u200c', ' ')
        .replace(Regex("\\s+"), " ")
        .trim()
}

fun parseCustomBannedKeywords(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.split(Regex("[\\n,،;؛]+"))
        .map { normalizePersianText(it) }
        .filter { it.length >= 2 }
}

fun evaluateListingModeration(
    title: String,
    description: String,
    priceDaily: Long,
    deposit: Long = 0L,
    imagesCount: Int = 0,
    rules: List<String> = emptyList(),
    customBannedKeywordsRaw: String? = null
): ListingModerationResult {
    val combined = (listOf(title, description) + rules).joinToString(" ")
    val normalized = normalizePersianText(combined)
    val flags = mutableListOf<String>()
    val matchedKeywords = mutableListOf<String>()
    var score = 0

    val allKeywords = (DEFAULT_BANNED_KEYWORDS.map(::normalizePersianText) +
        parseCustomBannedKeywords(customBannedKeywordsRaw)).distinct()

    for (kw in allKeywords) {
        if (kw.isNotEmpty() && normalized.contains(kw)) {
            matchedKeywords.add(kw)
        }
    }

    val blockedByKeywords = matchedKeywords.isNotEmpty()
    if (blockedByKeywords) {
        score += 70
        flags.add("کلمه ممنوعه/حساس: ${matchedKeywords.take(3).joinToString("، ")}")
    }

    val urlRegex = Regex("https?://|www\\.|t\\.me/|telegram\\.me/|instagram\\.com/|wa\\.me/|rubika\\.ir/", RegexOption.IGNORE_CASE)
    if (urlRegex.containsMatchIn(normalized)) {
        score += 35
        flags.add("وجود لینک خارجی یا شبکه اجتماعی در متن")
    }

    if (Regex("(?:\\d[\\s\\-]?){16}").containsMatchIn(normalized)) {
        score += 45
        flags.add("درج شماره کارت بانکی در متن آگهی")
    }

    if (Regex("(?:^|[^\\d])09\\d{9}(?:[^\\d]|$)").containsMatchIn(normalized)) {
        score += 20
        flags.add("درج شماره تماس در متن آگهی")
    }

    if (priceDaily in 1 until 10_000L) {
        score += 25
        flags.add("قیمت روزانه غیرواقعی (کمتر از ۱۰٬۰۰۰ تومان)")
    }
    if (deposit > 5_000_000_000L) {
        score += 25
        flags.add("مبلغ ودیعه بسیار بالا (نیازمند بررسی)")
    }
    if (description.trim().length < 20) {
        score += 15
        flags.add("توضیحات بسیار کوتاه")
    }
    if (imagesCount == 0) {
        score += 15
        flags.add("بدون تصویر")
    }

    score = score.coerceAtMost(100)
    val riskLevel = when {
        blockedByKeywords || score >= 50 -> ModerationRiskLevel.HIGH
        score >= 20 -> ModerationRiskLevel.MEDIUM
        else -> ModerationRiskLevel.LOW
    }

    return ListingModerationResult(
        riskLevel = riskLevel,
        score = score,
        flags = flags,
        matchedKeywords = matchedKeywords,
        blockedByKeywords = blockedByKeywords,
        eligibleForAutoApprove = !blockedByKeywords && riskLevel == ModerationRiskLevel.LOW
    )
}
