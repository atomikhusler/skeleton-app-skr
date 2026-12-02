package com.studio.skeleton

import android.app.Application
import com.studio.skeleton.core.app.AppContainer

class SkeletonApplication : Application() {
    val appContainer: AppContainer by lazy {
        AppContainer(this)
    }
}
