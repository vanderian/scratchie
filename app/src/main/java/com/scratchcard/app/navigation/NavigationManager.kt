package com.scratchcard.app.navigation

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class NavigationManager {
    private val _navigationCommands = MutableSharedFlow<NavigationCommand>(extraBufferCapacity = 1)
    val navigationCommands = _navigationCommands.asSharedFlow()

    fun navigate(command: NavigationCommand) {
        _navigationCommands.tryEmit(command)
    }
}

sealed class NavigationCommand {
    data class NavigateToRoute(val route: String) : NavigationCommand()
    object NavigateUp : NavigationCommand()
}