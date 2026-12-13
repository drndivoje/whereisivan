package rocks.drnd.whereisivan.client.datasource

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class ActivityApiTest {

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.i(any(), any()) } returns 0
        every { Log.w(any<String>(), any<String>()) } returns 0
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    private fun apiThrowing(exception: Throwable): ActivityApi {
        val client = HttpClient(MockEngine { throw exception }) {
            install(ContentNegotiation) { json() }
        }
        return ActivityApi(client, "http://localhost")
    }

    @Test
    fun `track rethrows CancellationException`() = runBlocking {
        val api = apiThrowing(CancellationException("cancelled"))
        assertThrows(CancellationException::class.java) {
            runBlocking { api.track("id", emptyList()) }
        }
        Unit
    }

    @Test
    fun `track returns error response on IOException`() = runBlocking {
        val response = apiThrowing(IOException("no network")).track("id", emptyList())
        assertTrue(response.isError)
    }
}
