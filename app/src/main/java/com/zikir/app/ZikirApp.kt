package com.zikir.app

import android.app.Application
import com.zikir.app.di.AppContainer

class ZikirApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
