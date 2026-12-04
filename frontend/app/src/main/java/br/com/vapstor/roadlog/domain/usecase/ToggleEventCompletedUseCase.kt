package br.com.vapstor.roadlog.domain.usecase

import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import br.com.vapstor.roadlog.util.Constants.STATUS_COMPLETED
import br.com.vapstor.roadlog.util.Constants.STATUS_PENDING
import javax.inject.Inject

/**
 *  UseCase para encapsular a regra de negócio de alternar a conclusão de um evento (COMPLETED <-> PENDING).
 */
class ToggleEventCompletedUseCase
    @Inject
    constructor(
        private val roadtripRepo: RoadtripRepo,
    ) {
        suspend operator fun invoke(eventId: String) {
            val currentStatus = roadtripRepo.getEventStatus(eventId) ?: STATUS_PENDING
            val nextStatus =
                if (currentStatus == STATUS_COMPLETED) {
                    STATUS_PENDING
                } else {
                    STATUS_COMPLETED
                }
            roadtripRepo.updateEventStatus(eventId, nextStatus)
        }
    }
