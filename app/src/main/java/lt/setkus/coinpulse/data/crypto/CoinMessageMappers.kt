package lt.setkus.coinpulse.data.crypto

import lt.setkus.coinpulse.domain.crypto.CoinMessage

fun CoinMessageDto.toCoinMessage(): CoinMessage {
    return CoinMessage(
        type = this.type,
        symbol_id = this.symbolId,
        sequence = this.sequence,
        time_exchange = this.timeExchange,
        time_coinapi = this.timeCoinApi,
        uuid = this.uuid,
        price = this.price,
        size = this.size,
        taker_side =  this.takerSide,
    )
}