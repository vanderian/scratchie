package com.scratchcard.app.ui.scratch

import androidx.lifecycle.viewModelScope
import com.scratchcard.app.data.repository.ScratchCardRepository
import com.scratchcard.app.navigation.NavigationCommand
import com.scratchcard.app.navigation.NavigationManager
import com.scratchcard.app.ui.base.BaseViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import timber.log.Timber

class ScratchViewModel(
    private val repository: ScratchCardRepository,
    private val navigationManager: NavigationManager
) : BaseViewModel<ScratchUiState, ScratchEvent>() {

    override fun initialState() = ScratchUiState()

    override fun onEvent(event: ScratchEvent) {
        when (event) {
            is ScratchEvent.ScratchCard -> scratchCard()
            is ScratchEvent.NavigateBack -> navigateBack()
        }
    }

    private fun scratchCard() {
        if (currentState.isScratching) return

        // Launch in viewModelScope - will be cancelled if ViewModel is cleared
        viewModelScope.launch {
            try {
                updateState { copy(isScratching = true, error = null) }
                Timber.d("Starting scratch operation")

                val code = repository.scratchCard()

                Timber.d("Scratch completed successfully with code: $code")
//                updateState { copy(isScratching = false, scratchedCode = code) }

                // Navigate back after successful scratch
                navigationManager.navigate(NavigationCommand.NavigateUp)

            } catch (e: CancellationException) {
                // Operation was cancelled - this is expected if user navigates away
                Timber.d("Scratch operation was cancelled")
                updateState { copy(isScratching = false) }
                throw e // Re-throw to properly handle cancellation
            } catch (e: Exception) {
                Timber.e(e, "Scratch operation failed")
                updateState {
                    copy(
                        isScratching = false,
                        error = e.message ?: "Unknown error occurred"
                    )
                }
            }
        }
    }

    private fun navigateBack() {
        navigationManager.navigate(NavigationCommand.NavigateUp)
    }
}

data class ScratchUiState(
    val isScratching: Boolean = false,
    val scratchedCode: String? = null,
    val error: String? = null
)

sealed class ScratchEvent {
    object ScratchCard : ScratchEvent()
    object NavigateBack : ScratchEvent()
}