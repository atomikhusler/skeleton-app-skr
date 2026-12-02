package com.studio.skeleton.core.app

import android.content.Context
import com.studio.skeleton.core.data.AppDatabase
import com.studio.skeleton.core.data.SampleItemDao

class AppContainer(context: Context) {
    private val appContext: Context = context.applicationContext

    val database: AppDatabase by lazy {
        AppDatabase.create(appContext)
    }

    val sampleItemDao: SampleItemDao by lazy {
        database.sampleItemDao()
    }
}
