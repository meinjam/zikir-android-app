package com.zikir.app.di

import android.content.Context
import com.zikir.app.data.repository.AndroidAssetReader
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.FeatureRepository
import com.zikir.app.data.repository.SettingsRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val contentRepository = ContentRepository(AndroidAssetReader(appContext.assets))
    val settingsRepository = SettingsRepository(appContext)
    val featureRepository = FeatureRepository(appContext)
}
