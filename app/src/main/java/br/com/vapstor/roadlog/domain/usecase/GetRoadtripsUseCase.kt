package br.com.vapstor.roadlog.domain.usecase

import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import javax.inject.Inject

/**
 *  UseCase para encapsular a lógica de negócio de buscar roadtrips
 */

class GetRoadtripsUseCase
    @Inject
    constructor(
        private val roadtripRepo: RoadtripRepo,
    ) {
        operator fun invoke() = roadtripRepo.observeRoadtrips()
    }
