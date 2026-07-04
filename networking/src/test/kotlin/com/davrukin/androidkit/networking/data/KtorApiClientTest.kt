package com.davrukin.androidkit.networking.data

import com.davrukin.androidkit.networking.domain.NetworkFailure
import com.davrukin.androidkit.networking.domain.NetworkResult
import com.davrukin.androidkit.networking.domain.get
import com.davrukin.androidkit.networking.domain.post
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.content.TextContent
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@Serializable
private data class RequestDto(val name: String)

@Serializable
private data class ResponseDto(val id: Int)

@OptIn(ExperimentalCoroutinesApi::class)
class KtorApiClientTest {

    private var lastRequest: HttpRequestData? = null

    private fun clientReturning(status: HttpStatusCode, body: String): KtorApiClient {
        val engine = MockEngine { request ->
            lastRequest = request
            respond(
                content = body,
                status = status,
                headers = headersOf("Content-Type", ContentType.Application.Json.toString()),
            )
        }
        val httpClient = HttpClient(engine) {
            expectSuccess = false
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                    },
                )
            }
        }
        return KtorApiClient(httpClient = httpClient, dispatcher = UnconfinedTestDispatcher())
    }

    @Test
    fun `post serializes a serializable body as JSON`() = runTest {
        val apiClient = clientReturning(HttpStatusCode.OK, """{"id": 7}""")

        val result: NetworkResult<ResponseDto> = apiClient.post("/things", RequestDto(name = "widget"))

        assertTrue(result is NetworkResult.Success)
        assertEquals(ResponseDto(id = 7), (result as NetworkResult.Success).data)
        val sentBody = lastRequest?.body as TextContent
        assertEquals("""{"name":"widget"}""", sentBody.text)
        assertEquals(ContentType.Application.Json, sentBody.contentType)
    }

    @Test
    fun `get deserializes a successful JSON response`() = runTest {
        val apiClient = clientReturning(HttpStatusCode.OK, """{"id": 3}""")

        val result: NetworkResult<ResponseDto> = apiClient.get("/things/3")

        assertTrue(result is NetworkResult.Success)
        assertEquals(ResponseDto(id = 3), (result as NetworkResult.Success).data)
    }

    @Test
    fun `non-2xx status maps to HttpError with the response body`() = runTest {
        val apiClient = clientReturning(HttpStatusCode.NotFound, """{"error": "missing"}""")

        val result: NetworkResult<ResponseDto> = apiClient.get("/things/404")

        assertTrue(result is NetworkResult.Error)
        val failure = (result as NetworkResult.Error).failure
        assertTrue(failure is NetworkFailure.HttpError)
        assertEquals(404, (failure as NetworkFailure.HttpError).statusCode)
        assertEquals("""{"error": "missing"}""", failure.body)
    }

    @Test
    fun `malformed JSON maps to Serialization failure`() = runTest {
        val apiClient = clientReturning(HttpStatusCode.OK, "not json at all")

        val result: NetworkResult<ResponseDto> = apiClient.get("/things/bad")

        assertTrue(result is NetworkResult.Error)
        assertTrue((result as NetworkResult.Error).failure is NetworkFailure.Serialization)
    }
}
