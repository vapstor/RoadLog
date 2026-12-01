package br.com.vapstor.roadlog.presentation.components

import android.os.Build
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// Os formatadores moderno e legado usam o mesmo padrão de saída.
private const val EVENT_DATE_PATTERN = "dd/MM/yyyy"
private val eventDateFormatter = DateTimeFormatter.ofPattern(EVENT_DATE_PATTERN)
private val isoDateTimePattern =
    Regex("""^(\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2})(?:\.(\d+))?(Z|[+-]\d{2}:?\d{2})?$""")

fun formatEventDate(value: String): String {
    if (value.isBlank()) {
        return "—"
    }

    // Datas com Z ou offset são convertidas para o fuso local antes da formatação.
    // Se o conteúdo não for uma data válida, preserva o texto original sem interromper a UI.
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            formatWithJavaTime(value)
        } else {
            formatWithLegacyDateApi(value)
        }
    }.getOrElse {
        value
    }
}

private fun formatWithJavaTime(value: String): String =
    runCatching {
        Instant.parse(value).atZone(ZoneId.systemDefault()).format(eventDateFormatter)
    }.getOrElse {
        OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.systemDefault()).format(eventDateFormatter)
    }

private fun formatWithLegacyDateApi(value: String): String {
    val match = isoDateTimePattern.matchEntire(value) ?: return value
    val timestamp = match.groupValues[1]
    val fraction = match.groupValues[2].take(3).padEnd(3, '0')
    val offset = match.groupValues[3]
    val zonePattern =
        when {
            offset.isEmpty() -> ""
            offset == "Z" || ':' in offset -> "XXX"
            else -> "XX"
        }
    val pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS$zonePattern"
    val parser =
        SimpleDateFormat(pattern, Locale.US).apply {
            isLenient = false
        }
    val parsePosition = ParsePosition(0)
    val date = parser.parse("$timestamp.$fraction$offset", parsePosition)
    if (date == null || parsePosition.index != timestamp.length + fraction.length + offset.length + 1) {
        return value
    }

    // APIs anteriores ao 26 usam SimpleDateFormat; a saída continua no fuso local do aparelho.
    return SimpleDateFormat(EVENT_DATE_PATTERN, Locale.forLanguageTag("pt-BR")).format(date)
}
