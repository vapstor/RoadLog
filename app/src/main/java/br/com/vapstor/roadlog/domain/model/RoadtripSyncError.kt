package br.com.vapstor.roadlog.domain.model

enum class RoadtripSyncErrorType {
    CONNECTION,
    TIMEOUT,
    SERVER,
    UNKNOWN,
}

/**
 * Exceção customizada de sincronização mapeada para a camada de domínio.
 */
class RoadtripSyncException(
    val type: RoadtripSyncErrorType,
) : Exception()
