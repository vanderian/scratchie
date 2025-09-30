package com.scratchcard.app.data.api

import com.scratchcard.app.data.model.VersionResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("version")
    suspend fun getVersion(@Query("code") code: String): VersionResponse
}