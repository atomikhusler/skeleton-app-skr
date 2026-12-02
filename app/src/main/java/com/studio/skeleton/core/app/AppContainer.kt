package com.studio.skeleton.core.app

import android.content.Context
import com.studio.skeleton.core.data.AppDatabase
import com.studio.skeleton.core.data.BackupManager
import com.studio.skeleton.core.data.PreferencesStore
import com.studio.skeleton.core.data.SampleItemDao
import com.studio.skeleton.core.network.ConnectivityObserver
import com.studio.skeleton.features.example.ExampleRepository

class AppContainer(context: Context) {
    private val appContext: Context = context.applicationContext

    val database: AppDatabase by lazy {
        AppDatabase.create(appContext)
    }

    val sampleItemDao: SampleItemDao by lazy {
        database.sampleItemDao()
    }

    val preferencesStore: PreferencesStore by lazy {
        PreferencesStore(appContext)
    }

    val connectivityObserver: ConnectivityObserver by lazy {
        ConnectivityObserver(appContext)
    }

    val exampleRepository: ExampleRepository by lazy {
        ExampleRepository(sampleItemDao)
    }

    val backupManager: BackupManager by lazy {
        BackupManager(
            context = appContext,
            contributors = listOf(exampleRepository),
        )
    }
}
