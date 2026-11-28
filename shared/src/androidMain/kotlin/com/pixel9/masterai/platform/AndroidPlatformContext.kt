package com.pixel9.masterai.platform

import android.app.Activity
import android.content.Context
import java.lang.ref.WeakReference

object AndroidPlatformContext {
    @Volatile
    private var appContextRef: Context? = null

    @Volatile
    private var activityRef: WeakReference<Activity>? = null

    fun initApplication(context: Context) {
        appContextRef = context.applicationContext
    }

    fun attachActivity(activity: Activity) {
        appContextRef = activity.applicationContext
        activityRef = WeakReference(activity)
    }

    fun detachActivity(activity: Activity) {
        if (activityRef?.get() === activity) {
            activityRef = null
        }
    }

    fun requireAppContext(): Context =
        checkNotNull(appContextRef) { "AndroidPlatformContext.initApplication() must be called first." }

    fun currentActivity(): Activity? = activityRef?.get()?.takeUnless { it.isFinishing || it.isDestroyed }
}
