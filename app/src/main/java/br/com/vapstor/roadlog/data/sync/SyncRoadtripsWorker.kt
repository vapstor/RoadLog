package br.com.vapstor.roadlog.data.sync

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import br.com.vapstor.roadlog.domain.usecase.RefreshRoadtripsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 *  Worker para sincronizar as roadtrips em background.
 */
@HiltWorker
class SyncRoadtripsWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted workerParams: WorkerParameters,
        private val refreshRoadtripsUseCase: RefreshRoadtripsUseCase,
    ) : CoroutineWorker(appContext, workerParams) {
        override suspend fun doWork(): Result {
            Log.i(TAG, "Starting roadtrip refresh")
            return refreshRoadtripsUseCase().fold(
                onSuccess = {
                    Log.i(TAG, "Roadtrip refresh completed")
                    Result.success()
                },
                onFailure = { throwable ->
                    Log.w(TAG, "Roadtrip refresh failed; scheduling retry", throwable)
                    Result.retry()
                },
            )
        }

        private companion object {
            const val TAG = "SyncRoadtripsWorker"
        }
    }
