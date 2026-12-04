package br.com.vapstor.roadlog.data.repository

import br.com.vapstor.roadlog.data.local.RoadtripDao
import br.com.vapstor.roadlog.data.mapper.RoadtripSyncErrorMapper
import br.com.vapstor.roadlog.data.mapper.toDomain
import br.com.vapstor.roadlog.data.mapper.toEntity
import br.com.vapstor.roadlog.data.remote.api.RoadtripApiService
import br.com.vapstor.roadlog.data.sync.RoadtripSyncScheduler
import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.domain.model.RoadtripSyncErrorType
import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import br.com.vapstor.roadlog.util.Utils
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

/**
 * Repositório offline-first de roadtrips.
 * Gerencia a persistência local no Room (SSOT), sincronização remota via Retrofit e agendamento background.
 */
class RoadtripRepoImpl
    @Inject
    constructor(
        private val apiService: RoadtripApiService,
        private val roadtripDao: RoadtripDao,
        private val syncScheduler: RoadtripSyncScheduler,
    ) : RoadtripRepo {
        private val _isServerConnected = MutableStateFlow(true)
        override val isServerConnected: StateFlow<Boolean> = _isServerConnected.asStateFlow()

        override fun observeRoadtrips(): Flow<List<Roadtrip>> =
            roadtripDao.observeRoadtrips().map { list ->
                list.map { it.toDomain() }
            }

        override suspend fun refreshRoadtrips(): Result<Unit> {
            val result =
                runCatching {
                    val pendingEvents = roadtripDao.getPendingSyncEvents()
                    for (event in pendingEvents) {
                        val roadtripId = roadtripDao.getRoadtripIdForEvent(event.id)
                        if (roadtripId != null) {
                            apiService.updateEventStatus(
                                roadtripId = roadtripId,
                                eventId = event.id,
                                body =
                                    RoadtripApiService.UpdateEventStatusRequest(
                                        status = event.status,
                                        updatedAt = event.updatedAt,
                                    ),
                            )
                            roadtripDao.clearPendingSync(event.id, event.updatedAt)
                        }
                    }

                    val dtos = apiService.getRoadtrips()
                    val roadtrips = dtos.map { it.toEntity() }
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
                onSuccess = {
                    _isServerConnected.value = true
                    Result.success(Unit)
                },
                onFailure = { throwable ->
                    val syncError = RoadtripSyncErrorMapper.map(throwable)
                    if (syncError.type != RoadtripSyncErrorType.UNKNOWN) {
                        _isServerConnected.value = false
                    }
                    Result.failure(syncError)
                },
            )
        }

        override suspend fun getEventStatus(eventId: String): String? = roadtripDao.getEventById(eventId)?.status

        override suspend fun updateEventStatus(
            eventId: String,
            newStatus: String,
        ) {
            if (roadtripDao.getEventById(eventId) == null) return

            val updatedAt = Utils.getTimeNowIsoUtc()
            roadtripDao.updateEventStatus(
                eventId = eventId,
                status = newStatus,
                updatedAt = updatedAt,
                isPendingSync = true,
            )
            syncScheduler.scheduleSync()
        }
    }
