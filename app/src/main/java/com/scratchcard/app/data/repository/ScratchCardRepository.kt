package com.scratchcard.app.data.repository

import com.scratchcard.app.data.model.ScratchCardState
import kotlinx.coroutines.flow.StateFlow

interface ScratchCardRepository {
    val cardState: StateFlow<ScratchCardState>
    suspend fun scratchCard(): String
    suspend fun activateCard(code: String): Result<Unit>
    fun resetCard()
}