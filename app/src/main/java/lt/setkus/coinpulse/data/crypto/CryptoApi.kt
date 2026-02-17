package lt.setkus.coinpulse.data.crypto

import arrow.core.Either
import arrow.core.catch
import arrow.core.raise.Raise
import arrow.core.raise.catch
import arrow.core.raise.context.bind
import arrow.core.raise.context.raise
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.serialization.kotlinx.json.json
import io.ktor.websocket.DefaultWebSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.readReason
import io.ktor.websocket.readText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import lt.setkus.coinpulse.domain.crypto.CryptoRepository
import lt.setkus.coinpulse.domain.crypto.CryptoRepository.Error.ConnectionClosed
import lt.setkus.coinpulse.domain.crypto.CryptoRepository.Error.NetworkError
import lt.setkus.coinpulse.domain.crypto.CryptoRepository.Error.SerializationError
import java.lang.AutoCloseable

class CryptoApi : AutoCloseable {
    private val coinApi = HttpClient(CIO) {
        install(WebSockets) {
            pingIntervalMillis = 20_000
        }
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(Logging) {
            level = LogLevel.ALL
        }
    }

    fun Raise<CryptoRepository.Error>.listenForMessages() = flow {
        coinApi.webSocket(
            host = "",
            port = 443,
            path = "",
        ) {
            readMessages().collect { emit(it) }
        }
    }

    context(_: Raise<CryptoRepository.Error>)
    private fun DefaultClientWebSocketSession.readMessages(): Flow<CoinMessageDto> = flow {
        tailrec suspend fun readNext() {
            val frame = catch({
                incoming.receive()
            }) {
                raise(NetworkError(500, "network error"))
            }

            when (frame) {
                is Frame.Text -> {
                    val message = frame.readText().parseText().bind()
                    emit(message)
                    readNext()
                }
                is Frame.Close -> raise(
                    ConnectionClosed(
                        frame.readReason()?.code,
                        frame.readReason()?.message
                    )
                )
                else -> readNext()
            }
        }

        readNext()
    }

    fun String.parseText() = Either.catch {
        Json.decodeFromString<CoinMessageDto>(this)
    }.mapLeft {
        when (it) {
            is SerializationException -> SerializationError(it)
            else -> CryptoRepository.Error.InvalidMessage(it)
        }
    }

    override fun close() = coinApi.close()
}