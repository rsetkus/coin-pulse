package lt.setkus.coinpulse.presentation.model

sealed interface CryptoPulseState {
    data object Loading : CryptoPulseState
    data class Error(val message: String) : CryptoPulseState
    data class Ok(val price: Double) : CryptoPulseState
}