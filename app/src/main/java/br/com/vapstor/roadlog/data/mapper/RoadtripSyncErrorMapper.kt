package br.com.vapstor.roadlog.data.mapper

import br.com.vapstor.roadlog.domain.model.RoadtripSyncErrorType
import br.com.vapstor.roadlog.domain.model.RoadtripSyncException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeoutException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

/**
 *  Mapper para converter exceções de sincronização de roadtrips em [RoadtripSyncException] com tipos específicos.
 */
internal object RoadtripSyncErrorMapper {
    fun map(throwable: Throwable): RoadtripSyncException {
        if (throwable is CancellationException) {
            throw throwable
        }

        val causes = generateSequence(throwable) { it.cause }
        val type =
            when {
                causes.any { it is SocketTimeoutException || it is TimeoutException } -> {
                    RoadtripSyncErrorType.TIMEOUT
                }

                causes.any { it is HttpException } -> {
                    RoadtripSyncErrorType.SERVER
                }

                causes.any {
                    it is ConnectException ||
                        it is UnknownHostException ||
                        it is NoRouteToHostException ||
                        it is SocketException ||
                        it is IOException
                } -> {
                    RoadtripSyncErrorType.CONNECTION
                }

                causes.any { cause ->
                    val message = cause.message.orEmpty().lowercase()
                    message.contains("failed to fetch") ||
                        message.contains("failed to connect") ||
                        message.contains("network is unreachable")
                } -> {
                    RoadtripSyncErrorType.CONNECTION
                }

                causes.any { cause ->
                    val message = cause.message.orEmpty().lowercase()
                    message.contains("timeout") || message.contains("timed out")
                } -> {
                    RoadtripSyncErrorType.TIMEOUT
                }

                else -> {
                    RoadtripSyncErrorType.UNKNOWN
                }
            }

        return RoadtripSyncException(type)
    }
}
