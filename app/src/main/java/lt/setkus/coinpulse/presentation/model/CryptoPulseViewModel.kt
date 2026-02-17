package lt.setkus.coinpulse.presentation.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arrow.core.raise.either
import arrow.core.raise.withError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import lt.setkus.coinpulse.domain.crypto.CryptoRepository

class CryptoPulseViewModel private constructor(
    private val pulseRepository: CryptoRepository
) : ViewModel() {

    val state: StateFlow<CryptoPulseState>
        field = MutableStateFlow<CryptoPulseState>(CryptoPulseState.Loading)

    fun listenPulse() = viewModelScope.launch {
        val result = either {
            withError({ it.message } ) {
                with(pulseRepository) { getCoinData() }
            }
        }

        state.value = result.fold(
            ifLeft = { CryptoPulseState.Error(it) },
            ifRight = {
                it.first()
            }
        )
    }

    companion object {
        context(pulseRepository: CryptoRepository)
        operator fun invoke() = CryptoPulseViewModel(pulseRepository)
    }
}