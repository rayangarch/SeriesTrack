package com.example.seriestrack.ui.util

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Précision d'une date renvoyée par l'API (certaines séries n'ont qu'une année). */
enum class DatePrecision { DATE_TIME, DAY, MONTH, YEAR }

data class ParsedDate(val date: Date, val precision: DatePrecision)

/**
 * Lecture et mise en forme des dates EpisoDate.
 *
 * L'API renvoie des formats variables : "2012-10-11 00:00:00" (épisodes, en GMT),
 * "2012-10-10", parfois "2012-10" ou seulement "2012".
 * `SimpleDateFormat` est utilisé (et non `java.time`) car minSdk = 24.
 */
object DateFormatter {

    private const val DAY_MS = 24L * 60 * 60 * 1000
    private val gmt: TimeZone = TimeZone.getTimeZone("GMT")

    private val inputPatterns = listOf(
        "yyyy-MM-dd HH:mm:ss" to DatePrecision.DATE_TIME,
        "yyyy-MM-dd" to DatePrecision.DAY,
        "yyyy-MM" to DatePrecision.MONTH,
        "yyyy" to DatePrecision.YEAR,
    )

    fun parse(raw: String?): ParsedDate? {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return null
        for ((pattern, precision) in inputPatterns) {
            val format = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = gmt
                isLenient = false
            }
            val position = ParsePosition(0)
            val date = format.parse(value, position)
            // On exige que toute la chaîne soit consommée ("2012" ne doit pas valider "2012-10-10")
            if (date != null && position.index == value.length) return ParsedDate(date, precision)
        }
        return null
    }

    /**
     * Date lisible dans la langue de l'appareil : "11 oct. 2012", "oct. 2012" ou "2012".
     * Une date avec heure (GMT) est convertie dans le fuseau [timeZone].
     * Une chaîne illisible est renvoyée telle quelle plutôt que perdue.
     */
    fun formatDisplay(
        raw: String?,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String? {
        val parsed = parse(raw) ?: return raw?.trim()?.takeIf { it.isNotEmpty() }
        val pattern = when (parsed.precision) {
            DatePrecision.DATE_TIME, DatePrecision.DAY -> "d MMM yyyy"
            DatePrecision.MONTH -> "MMM yyyy"
            DatePrecision.YEAR -> "yyyy"
        }
        val output = SimpleDateFormat(pattern, locale).apply {
            this.timeZone = if (parsed.precision == DatePrecision.DATE_TIME) timeZone else gmt
        }
        return output.format(parsed.date)
    }

    /**
     * Nombre de jours calendaires entre [now] et la date (0 = aujourd'hui, 1 = demain…),
     * ou `null` si la date est illisible.
     */
    fun daysUntil(
        raw: String?,
        now: Date = Date(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long? {
        val parsed = parse(raw) ?: return null
        val zone = if (parsed.precision == DatePrecision.DATE_TIME) timeZone else gmt
        val targetDay = (parsed.date.time + zone.getOffset(parsed.date.time)).floorDiv(DAY_MS)
        val today = (now.time + zone.getOffset(now.time)).floorDiv(DAY_MS)
        return targetDay - today
    }
}
