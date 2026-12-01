package br.com.vapstor.roadlog.domain.model

enum class RoadtripSyncErrorType {
    CONNECTION,
    TIMEOUT,
    SERVER,
    UNKNOWN,
}

class RoadtripSyncException(
    val type: RoadtripSyncErrorType,
) : Exception()
