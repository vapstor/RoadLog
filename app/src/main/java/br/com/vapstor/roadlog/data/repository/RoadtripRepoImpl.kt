package br.com.vapstor.roadlog.data.repository

import br.com.vapstor.roadlog.data.local.RoadtripDao
import br.com.vapstor.roadlog.data.mapper.RoadtripSyncErrorMapper
import br.com.vapstor.roadlog.data.mapper.toDomain
import br.com.vapstor.roadlog.data.mapper.toEntity
import br.com.vapstor.roadlog.data.remote.api.RoadtripApiService
import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoadtripRepoImpl
    @Inject
    constructor(
        private val apiService: RoadtripApiService,
        private val roadtripDao: RoadtripDao,
    ) : RoadtripRepo {
        override fun observeRoadtrips(): Flow<List<Roadtrip>> =
            roadtripDao.observeRoadtrips().map { list ->
                list.map { it.toDomain() }
            }

        override suspend fun refreshRoadtrips(): Result<Unit> {
            val result =
                runCatching {
                    val dtos = apiService.getRoadtrips()

                    val roadtrips = dtos.map { it.toEntity() }

                    // flatMap: retorna todas as cidades de todas as viagens em uma única lista
                    val cities =
                        dtos.flatMap { roadtripDto ->
                            roadtripDto.cities.map { cityDto ->
                                cityDto.toEntity(roadtripId = roadtripDto.id)
                            }
                        }

                    val events =
                        dtos.flatMap { roadtripDto ->
                            roadtripDto.cities.flatMap { cityDto ->
                                cityDto.events.map { eventDto ->
                                    eventDto.toEntity(cityId = cityDto.id)
                                }
                            }
                        }

                    roadtripDao.replaceAllRoadtrips(roadtrips, cities, events)
                }

            return result.fold(
                onSuccess = { Result.success(Unit) },
                onFailure = { throwable -> Result.failure(RoadtripSyncErrorMapper.map(throwable)) },
            )
        }
    }
