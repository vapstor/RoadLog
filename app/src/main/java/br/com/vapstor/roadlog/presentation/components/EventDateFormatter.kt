package br.com.vapstor.roadlog.presentation.components

import br.com.vapstor.roadlog.util.Constants
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// Os formatadores moderno e legado usam o mesmo padrão de saída.
private const val EVENT_DATE_PATTERN = Constants.ISO_DATE_PATTERN
private val eventDateFormatter = DateTimeFormatter.ofPattern(EVENT_DATE_PATTERN)

fun formatEventDate(value: String): String {
    if (value.isBlank()) {
        return "—"
    }

    // Datas com Z ou offset são convertidas para o fuso local antes da formatação.
    // Se o conteúdo não for uma data válida, preserva o texto original sem interromper a UI.
    return runCatching {
        formatWithJavaTime(value)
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
