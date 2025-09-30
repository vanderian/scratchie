package com.scratchcard.app.navigation

sealed class NavRoute(val route: String) {
    object Main : NavRoute("main")
    object Scratch : NavRoute("scratch")
    object Activation : NavRoute("activation")
}