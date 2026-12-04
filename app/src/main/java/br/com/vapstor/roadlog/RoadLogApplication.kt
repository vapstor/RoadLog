package br.com.vapstor.roadlog

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import br.com.vapstor.roadlog.data.sync.NetworkMonitor
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/** Inicializa Hilt e o WorkManager da aplicação. */
@HiltAndroidApp
class RoadLogApplication :
    Application(),
    Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() =
            Configuration
                .Builder()
                .setWorkerFactory(workerFactory)
                .build()

    @Inject
    lateinit var networkMonitor: NetworkMonitor

    override fun onCreate() {
        super.onCreate()
        networkMonitor.start()
    }
}
