package br.com.vapstor.roadlog.presentation

import br.com.vapstor.roadlog.domain.model.RoadtripSyncErrorType
import br.com.vapstor.roadlog.domain.model.RoadtripSyncException

/** Configurações visuais compartilhadas pela camada de apresentação. */
internal object PresentationConstants {
    const val MIN_REFRESH_DURATION_MS = 1_000L

    private const val CONNECTION_ERROR_MESSAGE =
        "Não foi possível conectar ao servidor.\nVerifique sua conexão."
    private const val TIMEOUT_ERROR_MESSAGE = "A conexão demorou mais que o esperado.\nTente novamente."
    private const val SERVER_ERROR_MESSAGE =
        "O servidor não conseguiu concluir a solicitação.\nTente novamente mais tarde."
    private const val GENERIC_ERROR_MESSAGE = "Não foi possível atualizar as roadtrips.\nTente novamente."

    const val ROADTRIP_NOT_FOUND_MESSAGE = "Roadtrip não encontrada."
    const val ROADTRIP_LOCAL_DATA_UNAVAILABLE_MESSAGE = "Os dados locais desta roadtrip não estão disponíveis."

    const val STATUS_CONNECTED = "Conectado"
    const val STATUS_SERVER_DISCONNECTED = "Desconectado do servidor"
    const val STATUS_OFFLINE = "Offline — modo local"

    fun errorMessage(throwable: Throwable): String =
        when ((throwable as? RoadtripSyncException)?.type) {
            RoadtripSyncErrorType.CONNECTION -> CONNECTION_ERROR_MESSAGE
            RoadtripSyncErrorType.TIMEOUT -> TIMEOUT_ERROR_MESSAGE
            RoadtripSyncErrorType.SERVER -> SERVER_ERROR_MESSAGE
            RoadtripSyncErrorType.UNKNOWN, null -> GENERIC_ERROR_MESSAGE
        }
}
