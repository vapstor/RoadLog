package br.com.vapstor.roadlog.data.remote.api

import br.com.vapstor.roadlog.data.remote.model.RoadtripDTO
import retrofit2.http.GET

interface RoadtripApiService {
    @GET("roadtrips")
    suspend fun getRoadtrips(): List<RoadtripDTO>
}
