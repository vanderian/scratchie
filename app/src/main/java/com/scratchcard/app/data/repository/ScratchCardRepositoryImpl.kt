package com.scratchcard.app.data.repository

import com.scratchcard.app.data.api.ApiClient
import com.scratchcard.app.data.model.ScratchCardState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import java.util.UUID

class ScratchCardRepositoryImpl(
    private val apiClient: ApiClient
) : ScratchCardRepository {

    private val _cardState = MutableStateFlow<ScratchCardState>(ScratchCardState.Unscratched)
    override val cardState: StateFlow<ScratchCardState> = _cardState.asStateFlow()

    override suspend fun scratchCard(): String {
        Timber.d("Starting scratch operation")
        // Simulate heavy operation (2 seconds)
        delay(2000)

        val code = UUID.randomUUID().toString()
        Timber.d("Generated code: $code")
        _cardState.value = ScratchCardState.Scratched(code)
        return code
    }

    override suspend fun activateCard(code: String): Result<Unit> {
        Timber.d("Starting activation for code: $code")
        return apiClient.validateCode(code)
            .map {
                Timber.d("Activation successful")
                _cardState.value = ScratchCardState.Activated(code)
            }
    }

    override fun resetCard() {
        Timber.d("Resetting card to initial state")
        _cardState.value = ScratchCardState.Unscratched
    }
}