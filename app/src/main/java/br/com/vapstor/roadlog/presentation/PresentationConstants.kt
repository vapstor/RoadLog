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
    const val PENDING_SYNC_LABEL = "Pendente de sincronização."
    const val OFFLINE_BANNER_MESSAGE =
        "Sem conexão com a internet. Seus dados continuam disponíveis neste dispositivo."

    const val EMPTY_EVENTS_MESSAGE = "Sem eventos cadastrados."
    const val EMPTY_ROADTRIPS_MESSAGE = "Nenhuma roadtrip encontrada."
    const val HOME_TITLE = "Minhas Roadtrips"
    const val HOME_SUBTITLE = "Selecione uma viagem para ver o roteiro completo"
    const val COLLAPSE_CITY_DESCRIPTION = "Colapsar cidade"
    const val EXPAND_CITY_DESCRIPTION = "Expandir cidade"
    const val STATUS_DESC_COMPLETED = "Concluído"
    const val STATUS_DESC_IN_PROGRESS = "Em andamento"
    const val STATUS_DESC_PENDING = "Pendente"
    const val STATUS_DESC_SKIPPED = "Ignorado"
    const val DISMISS_MESSAGE_DESCRIPTION = "Dispensar mensagem"
    const val RETRY_BUTTON_TEXT = "Tentar novamente"
    const val VIEW_DETAILS_DESCRIPTION = "Ver detalhes"
    const val SKIP_EVENT_DESCRIPTION = "Pular evento"
    const val UN_SKIP_EVENT_DESCRIPTION = "Desfazer pulo"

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
