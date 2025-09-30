package com.scratchcard.app.data.model

sealed class ScratchCardState {
    object Unscratched : ScratchCardState()
    data class Scratched(val code: String) : ScratchCardState()
    data class Activated(val code: String) : ScratchCardState()

    fun getDisplayState(): String = when (this) {
        is Unscratched -> "Unscratched"
        is Scratched -> "Scratched (Code: $code)"
        is Activated -> "Activated (Code: $code)"
    }

    fun canScratch(): Boolean = this is Unscratched
    fun canActivate(): Boolean = this is Scratched
}