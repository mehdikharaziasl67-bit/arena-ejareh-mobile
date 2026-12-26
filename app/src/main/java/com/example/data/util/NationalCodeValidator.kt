package com.example.data.util

/**
 * Validates a 10-digit Iranian national ID (کد ملی) using the official check-digit algorithm.
 */
fun isValidIranianNationalCode(raw: String): Boolean {
    val digits = toLatinDigits(raw).filter { it.isDigit() }
    if (digits.length != 10) return false
    if (digits.all { it == digits[0] }) return false
    val check = digits[9].digitToInt()
    var sum = 0
    for (i in 0 until 9) {
        sum += digits[i].digitToInt() * (10 - i)
    }
    val rem = sum % 11
    return if (rem < 2) check == rem else check == 11 - rem
}

fun normalizePhoneDigits(raw: String): String = toLatinDigits(raw).filter { it.isDigit() }
