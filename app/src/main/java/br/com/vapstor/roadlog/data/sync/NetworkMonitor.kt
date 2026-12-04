package br.com.vapstor.roadlog.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.logging.Logger
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Monitor reativo de conectividade de rede do dispositivo via [ConnectivityManager].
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
        private var defaultNetwork: Network? = null

        private val _isOnline = MutableStateFlow(checkInitialOnlineState())
        val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

        private fun checkInitialOnlineState(): Boolean {
            val activeNetworkCapabilities =
                connectivityManager.activeNetwork?.let(connectivityManager::getNetworkCapabilities)
            return activeNetworkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true &&
                activeNetworkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }

        fun start() {
            if (callback != null) return

            defaultNetwork = connectivityManager.activeNetwork

            // Cria um callback para monitorar mudanças na conectividade de rede.
            val networkCallback =
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        defaultNetwork = network
                    }

                    override fun onCapabilitiesChanged(
                        network: Network,
                        networkCapabilities: NetworkCapabilities,
                    ) {
                        if (defaultNetwork == network) {
                            updateOnlineState(
                                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                                    networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
                            )
                        }
                    }

                    override fun onLost(network: Network) {
                        if (defaultNetwork == network) {
                            defaultNetwork = null
                            updateOnlineState(false)
                        }
                        super.onLost(network)
                    }
                }

            connectivityManager.registerDefaultNetworkCallback(networkCallback)
            callback = networkCallback

            val initialOnline = checkInitialOnlineState()
            _isOnline.value = initialOnline
            if (initialOnline) {
                syncScheduler.scheduleSync()
            }
        }

        private fun updateOnlineState(isOnline: Boolean) {
            if (_isOnline.value == isOnline) return

            _isOnline.value = isOnline
            if (isOnline) {
                Logger.getLogger(NetworkMonitor::class.java.name).info("Network available, scheduling roadtrip sync")
                syncScheduler.scheduleSync()
            } else {
                Logger.getLogger(NetworkMonitor::class.java.name).info("Network lost")
            }
        }

        fun stop() {
            callback?.let {
                connectivityManager.unregisterNetworkCallback(it)
                callback = null
                defaultNetwork = null
            }
        }
    }
