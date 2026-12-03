package br.com.vapstor.roadlog.data.local

import br.com.vapstor.roadlog.data.local.model.EventEntity
import java.time.Instant

/**
 *  Resolver de conflitos LWW (Last Write Wins) para eventos.
 *  - Se o evento local estiver pendente de sincronização, ele prevalece.
 *  - Caso contrário, o evento com `updatedAt` mais recente prevalece.
 */
object EventLwwResolver {
    fun shouldClearPendingSync(
        currentEvent: EventEntity?,
        syncedUpdatedAt: String,
    ): Boolean =
        currentEvent != null &&
            currentEvent.isPendingSync &&
            currentEvent.updatedAt == syncedUpdatedAt

    fun resolve(localEvent: EventEntity?, serverEvent: EventEntity): EventEntity {
        if (localEvent == null) return serverEvent
        if (localEvent.isPendingSync) return localEvent

        return if (compareUpdatedAt(localEvent.updatedAt, serverEvent.updatedAt) >= 0) {
            localEvent
        } else {
            serverEvent
        }
    }

    private fun compareUpdatedAt(localUpdatedAt: String, serverUpdatedAt: String): Int {
        val localInstant = runCatching { Instant.parse(localUpdatedAt) }.getOrNull()
        val serverInstant = runCatching { Instant.parse(serverUpdatedAt) }.getOrNull()

        return if (localInstant != null && serverInstant != null) {
            localInstant.compareTo(serverInstant)
        } else {
            localUpdatedAt.compareTo(serverUpdatedAt)
        }
    }
}
