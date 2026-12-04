package br.com.vapstor.roadlog.di

import br.com.vapstor.roadlog.BuildConfig.ROADTRIP_BASE_URL
import br.com.vapstor.roadlog.data.remote.api.RoadtripApiService
import br.com.vapstor.roadlog.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Fornece o cliente Retrofit e a API usada pela sincronização de dados.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    val json =
        Json {
            ignoreUnknownKeys = true
        }

    val contentType = Constants.API_CONTENT_TYPE.toMediaType()

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit =
        Retrofit
            .Builder()
            .baseUrl(ROADTRIP_BASE_URL)
            .addConverterFactory(
                json.asConverterFactory(contentType),
            ).build()

    @Provides
    @Singleton
    fun provideRoadtripApiService(retrofit: Retrofit): RoadtripApiService =
        retrofit.create(RoadtripApiService::class.java)
}
