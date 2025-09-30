package com.scratchcard.app.di

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.scratchcard.app.data.api.ApiClient
import com.scratchcard.app.data.api.ApiService
import com.scratchcard.app.data.repository.ScratchCardRepository
import com.scratchcard.app.data.repository.ScratchCardRepositoryImpl
import com.scratchcard.app.navigation.NavigationManager
import com.scratchcard.app.ui.activation.ActivationViewModel
import com.scratchcard.app.ui.main.MainViewModel
import com.scratchcard.app.ui.scratch.ScratchViewModel
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

val networkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        }
    }

    single {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    single {
        val contentType = "application/json".toMediaType()
        Retrofit.Builder()
            .baseUrl("https://api.o2.sk/")
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory(contentType))
            .build()
    }

    single { get<Retrofit>().create(ApiService::class.java) }

    single { ApiClient(get()) }
}

val repositoryModule = module {
    single<ScratchCardRepository> { ScratchCardRepositoryImpl(get()) }
}

val viewModelModule = module {
    viewModel { MainViewModel(get(), get()) }
    viewModel { ScratchViewModel(get(), get()) }
    viewModel { ActivationViewModel(get(), get()) }
}

val navigationModule = module {
    single { NavigationManager() }
}

val appModule = listOf(
    networkModule,
    repositoryModule,
    viewModelModule,
    navigationModule
)