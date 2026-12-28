package com.example.util

import com.example.domain.model.AppLanguage
import com.example.domain.model.CurrencyUnit
import java.util.Calendar
import java.util.Locale

object Formatters {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val jalaliMonths = arrayOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )
    private val englishMonths = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun toLocalizedDigits(input: String, language: AppLanguage): String {
        if (language != AppLanguage.FA) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizeDigitsToAscii(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                in '0'..'9' -> sb.append(ch)
                else -> {}
            }
        }
        return sb.toString()
    }

    fun parseTomanInput(raw: String, currencyUnit: CurrencyUnit): Long? {
        val clean = normalizeDigitsToAscii(raw)
        if (clean.isEmpty()) return null
        val entered = clean.toLongOrNull() ?: return null
        if (entered < 0L) return null
        return if (currencyUnit == CurrencyUnit.RIAL) entered / 10L else entered
    }

    fun displayRawAmount(amountToman: Long, currencyUnit: CurrencyUnit): String {
        if (amountToman == 0L) return ""
        return (amountToman * currencyUnit.multiplierFromToman).toString()
    }

    fun formatNumberWithCommas(value: Long, language: AppLanguage): String {
        val isNegative = value < 0L
        val absStr = if (isNegative) (-value).toString() else value.toString()
        val sb = StringBuilder()
        var count = 0
        for (i in absStr.length - 1 downTo 0) {
            sb.append(absStr[i])
            count++
            if (count == 3 && i != 0) {
                sb.append(',')
                count = 0
            }
        }
        val formatted = if (isNegative) "-${sb.reverse()}" else sb.reverse().toString()
        return toLocalizedDigits(formatted, language)
    }

    fun formatMoney(
        amountToman: Long,
        currencyUnit: CurrencyUnit,
        language: AppLanguage,
        showUnit: Boolean = true
    ): String {
        val converted = amountToman * currencyUnit.multiplierFromToman
        val formattedNum = formatNumberWithCommas(converted, language)
        if (!showUnit) return formattedNum
        val unitLabel = when (currencyUnit) {
            CurrencyUnit.TOMAN -> if (language == AppLanguage.FA) "تومان" else "Toman"
            CurrencyUnit.RIAL -> if (language == AppLanguage.FA) "ریال" else "Rial"
        }
        return "$formattedNum $unitLabel"
    }

    fun formatPercent(percent: Int, language: AppLanguage): String {
        val num = toLocalizedDigits(percent.toString(), language)
        return if (language == AppLanguage.FA) "$num٪" else "$num%"
    }

    fun currentYearMonth(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1
        )
    }

    fun yearMonthFromMillis(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%04d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1
        )
    }

    fun recentYearMonths(count: Int): List<String> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val result = mutableListOf<String>()
        for (i in count - 1 downTo 0) {
            val c = cal.clone() as Calendar
            c.add(Calendar.MONTH, -i)
            result.add(
                String.format(
                    Locale.US,
                    "%04d-%02d",
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH) + 1
                )
            )
        }
        return result
    }

    fun previousYearMonth(yearMonth: String): String {
        val parts = yearMonth.split("-")
        if (parts.size != 2) return currentYearMonth()
        val year = parts[0].toIntOrNull() ?: return currentYearMonth()
        val month = parts[1].toIntOrNull() ?: return currentYearMonth()
        val cal = Calendar.getInstance()
        cal.set(year, month - 1, 1)
        cal.add(Calendar.MONTH, -1)
        return String.format(
            Locale.US,
            "%04d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1
        )
    }

    fun formatYearMonthLabel(yearMonth: String, language: AppLanguage, short: Boolean = false): String {
        val parts = yearMonth.split("-")
        if (parts.size != 2) return yearMonth
        val gYear = parts[0].toIntOrNull() ?: return yearMonth
        val gMonth = parts[1].toIntOrNull() ?: return yearMonth
        if (language == AppLanguage.FA) {
            // Use mid-month Gregorian date for accurate dominant Jalali month label
            val (jYear, jMonth, _) = gregorianToJalali(gYear, gMonth, 15)
            val mName = jalaliMonths.getOrElse(jMonth - 1) { "" }
            return if (short) mName else "$mName ${toLocalizedDigits(jYear.toString(), language)}"
        } else {
            val mName = englishMonths.getOrElse(gMonth - 1) { "" }
            return if (short) mName else "$mName $gYear"
        }
    }

    fun formatDate(millis: Long, language: AppLanguage): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)
        return if (language == AppLanguage.FA) {
            val (jYear, jMonth, jDay) = gregorianToJalali(gYear, gMonth, gDay)
            val monthName = jalaliMonths.getOrElse(jMonth - 1) { "" }
            "${toLocalizedDigits(jDay.toString(), language)} $monthName ${toLocalizedDigits(jYear.toString(), language)}"
        } else {
            val monthName = englishMonths.getOrElse(gMonth - 1) { "" }
            "$gDay $monthName $gYear"
        }
    }

    fun formatShortDate(millis: Long, language: AppLanguage): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)
        return if (language == AppLanguage.FA) {
            val (_, jMonth, jDay) = gregorianToJalali(gYear, gMonth, gDay)
            val monthName = jalaliMonths.getOrElse(jMonth - 1) { "" }
            "${toLocalizedDigits(jDay.toString(), language)} $monthName"
        } else {
            val monthName = englishMonths.getOrElse(gMonth - 1) { "" }
            "$gDay $monthName"
        }
    }

    fun daysElapsedForYearMonth(yearMonth: String): Int {
        val now = Calendar.getInstance()
        val currentYm = currentYearMonth()
        if (yearMonth == currentYm) {
            return now.get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
        }
        val parts = yearMonth.split("-")
        if (parts.size != 2) return 30
        val year = parts[0].toIntOrNull() ?: return 30
        val month = parts[1].toIntOrNull() ?: return 30
        val cal = Calendar.getInstance()
        cal.set(year, month - 1, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
    }

    /**
     * Exact Gregorian to Jalali (Solar Hijri) conversion algorithm.
     */
    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return Triple(jy, jm, jd)
    }
}
