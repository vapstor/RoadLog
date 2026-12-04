package br.com.vapstor.roadlog.domain.usecase

import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import br.com.vapstor.roadlog.util.Constants.STATUS_PENDING
import br.com.vapstor.roadlog.util.Constants.STATUS_SKIPPED
import javax.inject.Inject

/**
 *  UseCase para encapsular a regra de negócio de alternar o status de pulo de um evento (SKIPPED <-> PENDING).
 */
class ToggleEventSkippedUseCase
    @Inject
    constructor(
        private val roadtripRepo: RoadtripRepo,
    ) {
        suspend operator fun invoke(eventId: String) {
            val currentStatus = roadtripRepo.getEventStatus(eventId) ?: STATUS_PENDING
            val nextStatus =
                if (currentStatus == STATUS_SKIPPED) {
                    STATUS_PENDING
                } else {
                    STATUS_SKIPPED
                }
            roadtripRepo.updateEventStatus(eventId, nextStatus)
        }
    }
