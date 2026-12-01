package br.com.vapstor.roadlog.util

/**
 * Valores de status serializados pela API e persistidos no Room; mantenha-os estáveis.
 */
object RoadtripConstants {
    const val STATUS_PENDING = "PENDING"
    const val STATUS_IN_PROGRESS = "IN_PROGRESS"
    const val STATUS_COMPLETED = "COMPLETED"
    const val STATUS_SKIPPED = "SKIPPED"
}
