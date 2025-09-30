package com.scratchcard.app.ui.main

import androidx.lifecycle.viewModelScope
import com.scratchcard.app.data.model.ScratchCardState
import com.scratchcard.app.data.repository.ScratchCardRepository
import com.scratchcard.app.navigation.NavigationCommand
import com.scratchcard.app.navigation.NavigationManager
import com.scratchcard.app.navigation.NavRoute
import com.scratchcard.app.ui.base.BaseViewModel
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: ScratchCardRepository,
    private val navigationManager: NavigationManager
) : BaseViewModel<MainUiState, MainEvent>() {

    init {
        viewModelScope.launch {
            repository.cardState.collect { cardState ->
                updateState { copy(cardState = cardState) }
            }
        }
    }

    override fun initialState() = MainUiState()

    override fun onEvent(event: MainEvent) {
        when (event) {
            is MainEvent.NavigateToScratch -> navigateToScratch()
            is MainEvent.NavigateToActivation -> navigateToActivation()
            is MainEvent.ResetCard -> resetCard()
        }
    }

    private fun navigateToScratch() {
        navigationManager.navigate(NavigationCommand.NavigateToRoute(NavRoute.Scratch.route))
    }

    private fun navigateToActivation() {
        navigationManager.navigate(NavigationCommand.NavigateToRoute(NavRoute.Activation.route))
    }

    private fun resetCard() {
        repository.resetCard()
    }
}

data class MainUiState(
    val cardState: ScratchCardState = ScratchCardState.Unscratched
)

sealed class MainEvent {
    object NavigateToScratch : MainEvent()
    object NavigateToActivation : MainEvent()
    object ResetCard : MainEvent()
}