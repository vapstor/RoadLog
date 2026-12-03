package br.com.vapstor.roadlog.data.repository

import br.com.vapstor.roadlog.data.local.RoadtripDao
import br.com.vapstor.roadlog.data.mapper.RoadtripSyncErrorMapper
import br.com.vapstor.roadlog.data.mapper.toDomain
import br.com.vapstor.roadlog.data.mapper.toEntity
import br.com.vapstor.roadlog.data.remote.api.RoadtripApiService
import br.com.vapstor.roadlog.data.sync.RoadtripSyncScheduler
import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import br.com.vapstor.roadlog.util.EventTimestampProvider
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementação offline-first do repositório de roadtrips.
 *
 * - SSOT (Room): A UI observa exclusivamente o banco local via Flow reativo.
 * - Escrita e Sync: Alterações locais marcam `isPendingSync = true` com timestamp UTC e agendam envio via WorkManager.
 * - Consistência (LWW): Orquestra o merge entre dados locais e remotos priorizando pendências locais e o `updatedAt` mais recente.
 */
class RoadtripRepoImpl
    @Inject
    constructor(
        private val apiService: RoadtripApiService,
        private val roadtripDao: RoadtripDao,
        private val syncScheduler: RoadtripSyncScheduler,
        private val timestampProvider: EventTimestampProvider,
    ) : RoadtripRepo {
        override fun observeRoadtrips(): Flow<List<Roadtrip>> =
            roadtripDao.observeRoadtrips().map { list ->
                list.map { it.toDomain() }
            }

        override suspend fun refreshRoadtrips(): Result<Unit> {
            val result =
                runCatching {
                    // Drena os eventos pendentes de sincronização antes de buscar novos dados do servidor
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

        override suspend fun getEventStatus(eventId: String): String? = roadtripDao.getEventById(eventId)?.status

        override suspend fun updateEventStatus(
            eventId: String,
            newStatus: String,
        ) {
            // Serializa leitura e escrita para preservar a ordem dos toques consecutivos.

            if (roadtripDao.getEventById(eventId) == null) return
            val updatedAt = timestampProvider.nowIsoUtc()
            roadtripDao.updateEventStatus(
                eventId = eventId,
                status = newStatus,
                updatedAt = updatedAt,
                isPendingSync = true,
            )
            syncScheduler.scheduleSync()
        }
    }
