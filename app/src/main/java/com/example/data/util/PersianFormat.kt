package com.example.data.util

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToLong

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun toPersianDigits(input: Any): String {
    val str = input.toString()
    val sb = StringBuilder(str.length)
    for (ch in str) {
        if (ch in '0'..'9') {
            sb.append(PERSIAN_DIGITS[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun toLatinDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        when (ch) {
            in '۰'..'۹' -> sb.append((ch - '۰'))
            in '٠'..'٩' -> sb.append((ch - '٠'))
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

fun parsePersianNumberInput(raw: String): Long {
    val digits = toLatinDigits(raw).filter { it.isDigit() }
    return digits.toLongOrNull() ?: 0L
}

fun formatNumberFa(value: Long): String {
    val isNeg = value < 0
    val absStr = (if (isNeg) -value else value).toString()
    val sb = StringBuilder()
    var count = 0
    for (i in absStr.length - 1 downTo 0) {
        if (count > 0 && count % 3 == 0) {
            sb.append('٬')
        }
        sb.append(absStr[i])
        count++
    }
    if (isNeg) sb.append('-')
    return toPersianDigits(sb.reverse().toString())
}

fun formatToman(value: Long): String = "${formatNumberFa(value)} تومان"

fun formatCompactToman(value: Long): String {
    return if (value >= 1_000_000L) {
        val millions = value / 1_000_000.0
        val text = if (millions % 1.0 == 0.0) {
            millions.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.1f", millions).removeSuffix(".0")
        }
        "${toPersianDigits(text)} میلیون تومان"
    } else {
        formatToman(value)
    }
}

object ListingFees {
    const val ITEM: Long = 35_000L
    const val SHORT_STAY_PROPERTY: Long = 90_000L
    const val LONG_TERM_PROPERTY: Long = 120_000L
}

fun isLongTermRealEstate(
    categoryId: String,
    title: String,
    description: String = "",
    specs: List<com.example.data.model.SpecItem> = emptyList()
): Boolean {
    if (specs.any { it.label == "مدل قیمت‌گذاری" && it.value.contains("ماهانه") }) return true
    if (specs.any { it.label == "مدل قیمت‌گذاری" && it.value.contains("روزانه") }) return false
    if (categoryId != "real-estate") return false
    val hay = "$title $description"
    val shortStay = listOf("سوئیت", "سوییت", "اتاق", "ویلا", "اقامتگاه", "بوم‌گردی", "کلبه", "پانسیون", "هتل")
    if (shortStay.any { hay.contains(it) }) return false
    val longTerm = listOf("خانه", "خونه", "آپارتمان", "زمین", "مغازه", "دفتر", "اداری", "انبار", "سوله", "تجاری", "باغ")
    return longTerm.any { hay.contains(it) }
}

fun getListingRegistrationFee(
    categoryId: String,
    title: String,
    description: String = "",
    specs: List<com.example.data.model.SpecItem> = emptyList()
): Long {
    if (isLongTermRealEstate(categoryId, title, description, specs)) return ListingFees.LONG_TERM_PROPERTY
    if (categoryId == "real-estate") return ListingFees.SHORT_STAY_PROPERTY
    return ListingFees.ITEM
}

fun formatDurationFa(days: Int): String {
    val safe = max(1, days)
    return when {
        safe > 365 -> {
            val years = safe / 365
            val remDays = safe % 365
            val remMonths = remDays / 30
            if (remMonths > 0) {
                "${toPersianDigits(years)} سال و ${toPersianDigits(remMonths)} ماه (${toPersianDigits(safe)} روز)"
            } else {
                "${toPersianDigits(years)} سال و ${toPersianDigits(remDays)} روز"
            }
        }
        safe == 365 -> "۱۲ ماه (${toPersianDigits(365)} روز)"
        safe >= 30 -> {
            val months = safe / 30
            val remDays = safe % 30
            if (remDays == 0) "${toPersianDigits(months)} ماه (${toPersianDigits(safe)} روز)"
            else "${toPersianDigits(months)} ماه و ${toPersianDigits(remDays)} روز"
        }
        else -> "${toPersianDigits(safe)} روز"
    }
}

data class CostBreakdown(
    val days: Int,
    val appliedTier: String,
    val appliedTierLabel: String,
    val baseRentalFee: Long,
    val serviceFee: Long,
    val deposit: Long,
    val savings: Long,
    val totalEstimated: Long
)

fun calculateRentalCost(
    days: Int,
    priceDaily: Long,
    priceWeekly: Long?,
    priceMonthly: Long?,
    deposit: Long,
    isLongTermProperty: Boolean = false
): CostBreakdown {
    val safeDays = max(1, days)
    val fullDailyCost = safeDays * priceDaily
    val effectiveMonthly = if (priceMonthly != null && priceMonthly > 0L) priceMonthly else priceDaily * 30L

    var baseRentalFee = fullDailyCost
    var appliedTier = if (isLongTermProperty) "monthly" else "daily"
    var appliedTierLabel = if (isLongTermProperty) "تعرفه ماهانه" else "تعرفه روزانه"

    when {
        safeDays > 365 -> {
            baseRentalFee = if (isLongTermProperty || priceMonthly != null) {
                val years = safeDays / 365
                val remDays = safeDays % 365
                val remMonths = remDays / 30
                val remExtraDays = remDays % 30
                val perDayRem = if (isLongTermProperty) (effectiveMonthly / 30.0).roundToLong() else priceDaily
                years * (effectiveMonthly * 12L) + remMonths * effectiveMonthly + remExtraDays * perDayRem
            } else fullDailyCost
            appliedTier = "yearly"
            appliedTierLabel = "تعرفه سالانه (بیش از ۱۲ ماه)"
        }
        isLongTermProperty -> {
            val months = safeDays / 30
            val remDays = safeDays % 30
            baseRentalFee = months * effectiveMonthly + ((remDays / 30.0) * effectiveMonthly).roundToLong()
            appliedTier = "monthly"
            appliedTierLabel = if (safeDays >= 360) "تعرفه ماهانه (۱۲ ماه)" else "تعرفه ماهانه"
        }
        safeDays >= 30 && priceMonthly != null && priceMonthly > 0L -> {
            val months = safeDays / 30
            val remDays = safeDays % 30
            baseRentalFee = months * priceMonthly + remDays * priceDaily
            appliedTier = "monthly"
            appliedTierLabel = if (safeDays >= 360) "تعرفه ماهانه (۱ سال)" else "تعرفه ماهانه به‌صرفه"
        }
        safeDays >= 7 && priceWeekly != null && priceWeekly > 0L -> {
            val weeks = safeDays / 7
            val remDays = safeDays % 7
            baseRentalFee = weeks * priceWeekly + remDays * priceDaily
            appliedTier = "weekly"
            appliedTierLabel = "تعرفه هفتگی به‌صرفه"
        }
    }

    val savings = if (isLongTermProperty) 0L else max(0L, fullDailyCost - baseRentalFee)
    val serviceFee = 0L // Divar-style monetization: 0% renter commission
    return CostBreakdown(
        days = safeDays,
        appliedTier = appliedTier,
        appliedTierLabel = appliedTierLabel,
        baseRentalFee = baseRentalFee,
        serviceFee = serviceFee,
        deposit = deposit,
        savings = savings,
        totalEstimated = baseRentalFee + deposit
    )
}

fun formatRatingFa(rating: Double): String {
    val text = String.format(java.util.Locale.US, "%.1f", rating).removeSuffix(".0")
    return toPersianDigits(text)
}
