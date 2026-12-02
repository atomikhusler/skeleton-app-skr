package com.studio.skeleton

import android.app.Application
import com.studio.skeleton.core.app.AppContainer
import com.studio.skeleton.core.app.CrashHandler

class SkeletonApplication : Application() {
    val appContainer: AppContainer by lazy {
        AppContainer(this)
    }

    override fun onCreate() {
        super.onCreate()
        CrashHandler.install(this)
    }
}
