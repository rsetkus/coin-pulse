package lt.setkus.coinpulse.data.crypto

import arrow.core.raise.Raise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import lt.setkus.coinpulse.domain.crypto.CoinMessage
import lt.setkus.coinpulse.domain.crypto.CryptoRepository

class CryptoRepositoryImpl(
    private val api: CryptoApi = CryptoApi()
) : CryptoRepository {
    override suspend fun Raise<CryptoRepository.Error>.getCoinData(): Flow<CoinMessage> =
        with(api) { listenForMessages().map { it.toCoinMessage() } }

    override fun close() = api.close()
}