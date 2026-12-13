package rocks.drnd.whereisivan.client.datasource

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import rocks.drnd.whereisivan.client.LocationTimeStamp
private const val PREFIX: String = "api"
class ActivityApi(
    private val httpClient: HttpClient, private var remoteHost: String
) {
    private val pathPrefix: String  = "$remoteHost/$PREFIX/activity"

    suspend fun startActivity(startActivity: StartActivity): ApiResponse {
        return handleApiRequest {
            callApiWithBody(pathPrefix, startActivity)
        }
    }

    suspend fun stopActivity(stopActivity: StopActivity): ApiResponse {
        return handleApiRequest {
            callApiWithBody("$pathPrefix/stop", stopActivity)
        }
    }

    suspend fun track(activityId: String, locations: List<LocationTimeStamp>): ApiResponse {

        return handleApiRequest {
            callApiWithBody("$pathPrefix/$activityId/track", locations)
        }
    }

    private suspend inline fun <reified T> callApiWithBody(
        urlString: String, body: T
    ): HttpResponse = httpClient.post(urlString) {
        contentType(ContentType.Application.Json)
        accept(ContentType.Application.Json)
        setBody(body)
    }

    private suspend fun handleApiRequest(getResponse: suspend () -> HttpResponse): ApiResponse {
        try {
            val httpResponse = getResponse()
            val bodyAsText = httpResponse.bodyAsText()
            return if (httpResponse.status.value == 200) {
                Log.i(
                    this.javaClass.name,
                    "Successful Remote [status: ${httpResponse.status.value} body: $bodyAsText]"
                )
                ApiResponse(body = bodyAsText)

            } else {
                Log.w(
                    this.javaClass.name, "Failed Remote [status: ${httpResponse.status.value}]"
                )
                ApiResponse(
                    body = bodyAsText,
                    isError = true,
                    errorMessage = "Fail to start activity. Response code: ${httpResponse.status.value}"
                )
            }

        } catch (e: CancellationException) {
            throw e
        } catch (
            e: Throwable
        ) {
            Log.w(this.javaClass.name, "Fail to start activity. Error: ${e.message}")

            return ApiResponse(
                isError = true,
                errorMessage = "Fail to connect to remote server. Check your internet connection."
            )
        }

    }
}

data class ApiResponse(
    val body: String = "", val isError: Boolean = false, val errorMessage: String = ""
)

@Serializable
data class StartActivity(
    val startTime: Long = 0L,
)

@Serializable
data class StopActivity(
    val activityId: String = ""
)