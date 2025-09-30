package com.scratchcard.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class VersionResponse(
    val android: String
)

class ActivationException(message: String) : Exception(message)