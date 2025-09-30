package com.scratchcard.app.data.api

import com.scratchcard.app.data.model.ActivationException
import com.scratchcard.app.data.model.VersionResponse
import timber.log.Timber

class ApiClient(private val apiService: ApiService) {

    suspend fun validateCode(code: String): Result<VersionResponse> = runCatching {
        Timber.d("Validating code: $code")
        val response = apiService.getVersion(code)
        Timber.d("Received response: $response")

        val androidVersion = response.android.toLongOrNull()
            ?: throw ActivationException("Invalid response format")

        if (androidVersion > ACTIVATION_THRESHOLD) {
            response
        } else {
            throw ActivationException("Activation failed: version $androidVersion is not greater than $ACTIVATION_THRESHOLD")
        }
    }.onFailure { error ->
        Timber.e(error, "API call failed")
    }

    companion object {
        private const val ACTIVATION_THRESHOLD = 277028L
    }
}