package br.com.vapstor.roadlog.data.mapper

import br.com.vapstor.roadlog.domain.model.RoadtripSyncErrorType
import java.net.ConnectException
import java.net.SocketTimeoutException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoadtripSyncErrorMapperTest {
    @Test
    fun connectionExceptionsMapToConnectionErrorWithoutRawMessage() {
        val error = RoadtripSyncErrorMapper.map(ConnectException("Failed to connect to localhost"))

        assertEquals(RoadtripSyncErrorType.CONNECTION, error.type)
        assertNull(error.message)
    }

    @Test
    fun browserStyleFetchFailureMapsToConnectionError() {
        val error = RoadtripSyncErrorMapper.map(IllegalStateException("TypeError: Failed to fetch"))

        assertEquals(RoadtripSyncErrorType.CONNECTION, error.type)
    }

    @Test
    fun timeoutMapsToTimeoutError() {
        val error = RoadtripSyncErrorMapper.map(SocketTimeoutException("Read timed out"))

        assertEquals(RoadtripSyncErrorType.TIMEOUT, error.type)
    }
}
