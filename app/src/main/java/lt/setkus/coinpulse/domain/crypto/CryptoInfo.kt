package lt.setkus.coinpulse.domain.crypto

import arrow.core.raise.Raise
import kotlinx.coroutines.flow.Flow

data class CoinMessage(
    val type: String,
    val symbol_id: String,
    val sequence: String,
    val time_exchange: String,
    val time_coinapi: String,
    val uuid: String,
    val price: Double,
    val size: Double,
    val taker_side: String,
)

interface CryptoRepository : AutoCloseable {
    sealed interface Error {
        val message: String

        data class NetworkError(
            val statusCode: Int?,
            override val message: String
        ) : Error

        data class SerializationError(
            val error: IllegalArgumentException
        ) : Error {
            override val message: String = error.message ?: error.toString()
        }

        data class InvalidMessage(
            val error: Throwable?
        ) : Error {
            override val message: String = error?.message ?: "Unknown error"
        }

        data class ConnectionClosed(
            val code: Short?, val msg: String?
        ) : Error {
            override val message = msg ?: code?.toString() ?: "Connection closed for unknown reason"
        }
    }

    suspend fun Raise<Error>.getCoinData(): Flow<CoinMessage>
}