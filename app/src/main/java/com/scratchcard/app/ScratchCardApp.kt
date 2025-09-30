package com.scratchcard.app

import android.app.Application
import android.content.pm.ApplicationInfo
import com.scratchcard.app.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

class ScratchCardApp : Application() {

    override fun onCreate() {
        super.onCreate()

        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebuggable) {
            Timber.plant(Timber.DebugTree())
        }

        startKoin {
            androidLogger(if (isDebuggable) Level.ERROR else Level.NONE)
            androidContext(this@ScratchCardApp)
            modules(appModule)
        }

        Timber.d("ScratchCardApp initialized")
    }
}