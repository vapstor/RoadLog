package br.com.vapstor.roadlog.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.logging.Logger
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 *  Classe responsável por monitorar a conectividade de rede e acionar a sincronização de roadtrips quando a internet estiver disponível.
 */
@Singleton
class NetworkMonitor
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val syncScheduler: RoadtripSyncScheduler,
    ) {
        private val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        private var callback: ConnectivityManager.NetworkCallback? = null

        private val _isOnline = MutableStateFlow(checkInitialOnlineState())
        val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

        private val _networkAvailable = MutableSharedFlow<Unit>(replay = 0, extraBufferCapacity = 1)
        val networkAvailable: SharedFlow<Unit> = _networkAvailable.asSharedFlow()

        private val _networkLost = MutableSharedFlow<Unit>(replay = 0, extraBufferCapacity = 1)
        val networkLost: SharedFlow<Unit> = _networkLost.asSharedFlow()

        private fun checkInitialOnlineState(): Boolean {
            val activeNetworkCapabilities =
                connectivityManager.activeNetwork?.let(connectivityManager::getNetworkCapabilities)
            return activeNetworkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true &&
                activeNetworkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }

        fun start() {
            if (callback != null) return

            // Aguarda uma rede com acesso à internet confirmado pelo Android.
            val request =
                NetworkRequest
                    .Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    .build()

            //  Cria um callback para ser notificado quando a rede estiver disponível
            val networkCallback =
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        Logger
                            .getLogger(NetworkMonitor::class.java.name)
                            .info("Network available, scheduling roadtrip sync")
                        _isOnline.value = true
                        _networkAvailable.tryEmit(Unit)
                        syncScheduler.scheduleSync()
                    }

                    override fun onLost(network: Network) {
                        Logger
                            .getLogger(NetworkMonitor::class.java.name)
                            .info("Network lost")
                        _isOnline.value = false
                        _networkLost.tryEmit(Unit)
                        super.onLost(network)
                    }
                }

            // O método registerNetworkCallback registra o callback para receber
            //   notificações de conectividade de rede com base no NetworkRequest fornecido.
            //   Quando a rede estiver disponível, o método onAvailable será chamado,
            //   e a sincronização de roadtrips será agendada.
            connectivityManager.registerNetworkCallback(request, networkCallback)
            callback = networkCallback

            // Aciona uma sincronização também quando a rede já estava disponível ao iniciar o app.
            val initialOnline = checkInitialOnlineState()
            _isOnline.value = initialOnline
            if (initialOnline) {
                _networkAvailable.tryEmit(Unit)
                syncScheduler.scheduleSync()
            }
        }

        fun stop() {
            callback?.let {
                connectivityManager.unregisterNetworkCallback(it)
                callback = null
            }
        }
    }
