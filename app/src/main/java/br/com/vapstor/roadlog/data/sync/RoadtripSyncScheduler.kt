package br.com.vapstor.roadlog.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 *  Classe responsável por agendar a sincronização das roadtrips em background.
 */
class RoadtripSyncScheduler
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        fun scheduleSync() {
            val constraints =
                Constraints
                    .Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

            //  Cria uma solicitação de trabalho único para sincronizar as roadtrips.
            //  Define as restrições de rede (NetworkType.CONNECTED) e a política de backoff para lidar com falhas
            //  BackoffPolicy.EXPONENTIAL: Aumenta o tempo de espera entre as tentativas de execução do trabalho em caso de falha
            //  WorkRequest.MIN_BACKOFF_MILLIS: Define o tempo mínimo de espera entre as tentativas de execução do trabalho em caso de falha
            val request =
                OneTimeWorkRequestBuilder<SyncRoadtripsWorker>()
                    .setConstraints(constraints)
                    .setBackoffCriteria(
                        BackoffPolicy.EXPONENTIAL,
                        WorkRequest.MIN_BACKOFF_MILLIS,
                        TimeUnit.MILLISECONDS,
                    ).build()

            //  Enfileira o trabalho único com o WorkManager, garantindo que apenas uma instância do trabalho seja executada por vez
            //  UNIQUE_WORK_NAME: Nome único para o trabalho, permitindo que o WorkManager identifique e gerencie o trabalho corretamente
            //  ExistingWorkPolicy.KEEP: Se já houver um trabalho com o mesmo nome em execução, a nova solicitação será ignorada
            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_WORK_NAME,
                ExistingWorkPolicy.KEEP,
                request,
            )
        }

        companion object {
            private const val UNIQUE_WORK_NAME = "sync_roadtrips_work"
        }
    }
