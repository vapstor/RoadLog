package br.com.vapstor.roadlog.util

/**
 * Valores de status serializados pela API e persistidos no Room; mantenha-os estáveis.
 */
object Constants {
    const val STATUS_PENDING = "PENDING"
    const val STATUS_IN_PROGRESS = "IN_PROGRESS"
    const val STATUS_COMPLETED = "COMPLETED"
    const val STATUS_SKIPPED = "SKIPPED"

    const val DATABASE_NAME = "roadlog.db"
    const val ROADTRIP_DETAIL_ARG = "roadtripId"
    const val API_CONTENT_TYPE = "application/json"
    const val SYNC_WORK_NAME = "sync_roadtrips_work"
    const val ISO_DATE_PATTERN = "dd/MM/yyyy HH:mm"
    const val THEME_PREFERENCES = "roadlog_theme_preferences"
    const val THEME_DARK_KEY = "dark_theme"
}
