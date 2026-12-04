package br.com.vapstor.roadlog.di

import android.content.Context
import androidx.room3.Room
import br.com.vapstor.roadlog.data.local.RoadtripDao
import br.com.vapstor.roadlog.data.local.RoadtripDatabase
import br.com.vapstor.roadlog.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Fornece o banco Room e o DAO usados pelo repositório local. */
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
                name = Constants.DATABASE_NAME,
            ).build()

    @Provides
    @Singleton
    fun provideRoadtripDao(
        database: RoadtripDatabase,
    ): RoadtripDao = database.roadtripDao()
}
