package br.com.vapstor.roadlog.domain.usecase

import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import javax.inject.Inject

/**
 *  UseCase para encapsular a lógica de negócio de atualizar os roadtrips
 */
class RefreshRoadtripsUseCase
    @Inject
    constructor(
        private val roadtripRepo: RoadtripRepo,
    ) {
        suspend operator fun invoke(): Result<Unit> = roadtripRepo.refreshRoadtrips()
    }
