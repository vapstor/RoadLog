package br.com.vapstor.roadlog.domain.model

enum class RoadtripSyncErrorType {
    CONNECTION,
    TIMEOUT,
    SERVER,
    UNKNOWN,
}

/**
 *  Exceção customizada para representar erros de sincronização de roadtrips.
 *  O tipo de erro é representado pelo enum [RoadtripSyncErrorType].
 */
class RoadtripSyncException(
    val type: RoadtripSyncErrorType,
) : Exception()
