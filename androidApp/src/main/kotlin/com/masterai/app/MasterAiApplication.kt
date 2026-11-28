package com.masterai.app

import android.app.Application
import com.masterai.app.platform.AndroidPlatformContext

class MasterAiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidPlatformContext.initApplication(this)
    }
}
