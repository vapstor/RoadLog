package br.com.vapstor.roadlog.di

import br.com.vapstor.roadlog.data.repository.RoadtripRepoImpl
import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Liga a interface de domínio à implementação offline-first do repositório. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindRoadtripRepo(
        impl: RoadtripRepoImpl,
    ): RoadtripRepo
}
