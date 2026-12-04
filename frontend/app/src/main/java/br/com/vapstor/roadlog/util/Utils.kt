package br.com.vapstor.roadlog.util

import java.time.Instant
import java.time.format.DateTimeFormatter

/**
 * Utilitários gerais do aplicativo.
 * Provedor centralizado de timestamps UTC no formato ISO-8601 para LWW e sincronização.
 */
object Utils {
    fun getTimeNowIsoUtc(): String =
        DateTimeFormatter.ISO_INSTANT.format(Instant.now())
}
