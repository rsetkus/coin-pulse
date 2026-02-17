package lt.setkus.coinpulse.data.crypto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CoinMessageDto(
    @SerialName("type")
    val type: String,
    @SerialName("symbol_id")
    val symbolId: String,
    @SerialName("sequence")
    val sequence: String,
    @SerialName("time_exchange")
    val timeExchange: String,
    @SerialName("time_coinapi")
    val timeCoinApi: String,
    @SerialName("uuid")
    val uuid: String,
    @SerialName("price")
    val price: Double,
    @SerialName("size")
    val size: Double,
    @SerialName("taker_side")
    val takerSide: String,
)