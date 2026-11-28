package com.pixel9.masterai

import android.app.Application
import com.pixel9.masterai.platform.AndroidPlatformContext

class MasterAiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidPlatformContext.initApplication(this)
    }
}
