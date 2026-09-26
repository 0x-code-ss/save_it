package com.phi.nance

import android.app.Application
import com.phi.nance.di.appModule
import com.phi.nance.di.databaseModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class PhiNanceApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@PhiNanceApp)
            modules(databaseModule, appModule)
        }
    }
}
