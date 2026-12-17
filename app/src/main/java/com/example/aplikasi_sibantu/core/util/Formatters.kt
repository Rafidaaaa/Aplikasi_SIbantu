package com.example.aplikasi_sibantu.core.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object SiBantuFormatters {
    private val idLocale = Locale.Builder()
        .setLanguage("id")
        .setRegion("ID")
        .build()

    private val wibTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")

    private val rupiahSymbols = DecimalFormatSymbols(idLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    /**
     * Format nominal rupiah sesuai desain.md: "Rp 75.000".
     */
    fun formatRupiah(amount: Long): String {
        val formatter = DecimalFormat("#,###", rupiahSymbols)
        return "Rp ${formatter.format(amount)}"
    }

    /**
     * Format jarak dalam km dengan koma desimal sesuai desain.md: "1,2 km".
     */
    fun formatDistanceKm(distanceKm: Double): String {
        val formatter = DecimalFormat("0.0", rupiahSymbols)
        return "${formatter.format(distanceKm)} km"
    }

    /**
     * Format waktu relatif berbahasa Indonesia untuk daftar notifikasi.
     */
    fun formatRelativeTime(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffMillis = (nowMillis - timestampMillis).coerceAtLeast(0L)
        val minutes = diffMillis / 60_000L
        val hours = minutes / 60L
        val days = hours / 24L

        return when {
            minutes < 1L -> "Baru saja"
            minutes < 60L -> "$minutes menit lalu"
            hours < 24L -> "$hours jam lalu"
            days < 7L -> "$days hari lalu"
            else -> formatDateTimeWib(timestampMillis)
        }
    }

    /**
     * Format tanggal & jam zona WIB (Asia/Jakarta) sesuai PRD bagian 7.
     */
    fun formatDateTimeWib(timestampMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", idLocale).apply {
            timeZone = wibTimeZone
        }
        return "${sdf.format(Date(timestampMillis))} WIB"
    }

    /**
     * Format waktu detail notifikasi sesuai desain 18:
     * "Hari ini, 10:15 WIB" / "Kemarin, 14:20 WIB" / "15 Des 2026, 10:15 WIB".
     */
    fun formatDetailTimeWib(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val targetCal = Calendar.getInstance(wibTimeZone).apply { timeInMillis = timestampMillis }
        val nowCal = Calendar.getInstance(wibTimeZone).apply { timeInMillis = nowMillis }
        val timeOnly = SimpleDateFormat("HH:mm", idLocale).apply {
            timeZone = wibTimeZone
        }.format(Date(timestampMillis))

        val isSameYear = targetCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)
        val dayDiff = nowCal.get(Calendar.DAY_OF_YEAR) - targetCal.get(Calendar.DAY_OF_YEAR)

        return when {
            isSameYear && dayDiff == 0 -> "Hari ini, $timeOnly WIB"
            isSameYear && dayDiff == 1 -> "Kemarin, $timeOnly WIB"
            else -> formatDateTimeWib(timestampMillis)
        }
    }
}
