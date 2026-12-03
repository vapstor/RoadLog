package br.com.vapstor.roadlog.domain.model

import br.com.vapstor.roadlog.util.Constants

/**
 *  Resumo do progresso de uma viagem, calculado a partir dos eventos observados.
 */
data class ProgressSummary(
    val totalCount: Int,
    val completedCount: Int,
    val skippedCount: Int,
    val pendingCount: Int,
) {
    val completedPercentage: Float =
        if (totalCount == 0) 0f else completedCount.toFloat() / totalCount

    val completedPercentageText: String =
        "${(completedPercentage * 100).toInt()}%"
}

object ProgressRules {
    fun summarize(events: List<Event>): ProgressSummary {
        val completedCount =
            events.count { it.status == Constants.STATUS_COMPLETED }
        val skippedCount =
            events.count { it.status == Constants.STATUS_SKIPPED }
        val pendingCount =
            events.count {
                it.status != Constants.STATUS_COMPLETED &&
                    it.status != Constants.STATUS_SKIPPED
            }
        return ProgressSummary(
            totalCount = events.size,
            completedCount = completedCount,
            skippedCount = skippedCount,
            pendingCount = pendingCount,
        )
    }

    fun summarizeByCity(cities: List<City>): Map<String, ProgressSummary> =
        cities.associate { city -> city.id to summarize(city.events) }

    fun shouldShowPendingSyncFooter(
        isOnline: Boolean,
        hasPendingSync: Boolean,
    ): Boolean = !isOnline && hasPendingSync
}
