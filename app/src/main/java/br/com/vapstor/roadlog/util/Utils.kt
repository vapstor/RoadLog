package br.com.vapstor.roadlog.util

import java.time.Instant
import java.time.format.DateTimeFormatter

object Utils {
    fun getTimeNowIsoUtc(): String =
        DateTimeFormatter.ISO_INSTANT.format(Instant.now())
}

open class EventTimestampProvider
    @javax.inject.Inject
    constructor() {
        private var lastInstant: Instant = Instant.EPOCH

        @Synchronized
        open fun nowIsoUtc(): String {
            val now = Instant.now()
            val monotonicInstant = if (now <= lastInstant) lastInstant.plusNanos(1) else now
            lastInstant = monotonicInstant
            return DateTimeFormatter.ISO_INSTANT.format(monotonicInstant)
        }
    }
