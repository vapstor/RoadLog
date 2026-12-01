package br.com.vapstor.roadlog.di

import android.content.Context
import androidx.room3.Room
import br.com.vapstor.roadlog.data.local.RoadtripDao
import br.com.vapstor.roadlog.data.local.RoadtripDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideRoadtripDatabase(
        @ApplicationContext context: Context,
    ): RoadtripDatabase =
        Room
            .databaseBuilder(
                context = context,
                klass = RoadtripDatabase::class.java,
                name = "roadlog.db",
            ).build()

    @Provides
    @Singleton
    fun provideRoadtripDao(
        database: RoadtripDatabase,
    ): RoadtripDao = database.roadtripDao()
}
