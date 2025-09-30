package com.scratchcard.app.ui.activation

import androidx.lifecycle.viewModelScope
import com.scratchcard.app.data.model.ScratchCardState
import com.scratchcard.app.data.repository.ScratchCardRepository
import com.scratchcard.app.navigation.NavigationCommand
import com.scratchcard.app.navigation.NavigationManager
import com.scratchcard.app.ui.base.BaseViewModel
import kotlinx.coroutines.launch
import timber.log.Timber

class ActivationViewModel(
    private val repository: ScratchCardRepository,
    private val navigationManager: NavigationManager
) : BaseViewModel<ActivationUiState, ActivationEvent>() {

    init {
        viewModelScope.launch {
            repository.cardState.collect { cardState ->
                val code = when (cardState) {
                    is ScratchCardState.Scratched -> cardState.code
                    is ScratchCardState.Activated -> cardState.code
                    else -> null
                }
                updateState { copy(code = code) }
            }
        }
    }

    override fun initialState() = ActivationUiState()

    override fun onEvent(event: ActivationEvent) {
        when (event) {
            is ActivationEvent.ActivateCard -> activateCard()
            is ActivationEvent.DismissError -> dismissError()
            is ActivationEvent.NavigateBack -> navigateBack()
        }
    }

    private fun activateCard() {
        val code = currentState.code ?: return
        if (currentState.isActivating) return

        // Launch in viewModelScope - will continue even if ViewModel is cleared
        // This is intentional as per requirements
        viewModelScope.launch {
            try {
                updateState { copy(isActivating = true, error = null, showErrorDialog = false) }
                Timber.d("Starting activation for code: $code")

                val result = repository.activateCard(code)

                result.onSuccess {
                    Timber.d("Activation successful")
//                    updateState { copy(isActivating = false) }
                    // Navigate back after successful activation
                    navigationManager.navigate(NavigationCommand.NavigateUp)
                }.onFailure { error ->
                    Timber.e(error, "Activation failed")
                    updateState {
                        copy(
                            isActivating = false,
                            error = error.message ?: "Activation failed",
                            showErrorDialog = true
                        )
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Unexpected error during activation")
                updateState {
                    copy(
                        isActivating = false,
                        error = e.message ?: "Unknown error occurred",
                        showErrorDialog = true
                    )
                }
            }
        }
    }

    private fun dismissError() {
        updateState { copy(showErrorDialog = false) }
    }

    private fun navigateBack() {
        navigationManager.navigate(NavigationCommand.NavigateUp)
    }
}

data class ActivationUiState(
    val code: String? = null,
    val isActivating: Boolean = false,
    val error: String? = null,
    val showErrorDialog: Boolean = false
)

sealed class ActivationEvent {
    object ActivateCard : ActivationEvent()
    object DismissError : ActivationEvent()
    object NavigateBack : ActivationEvent()
}