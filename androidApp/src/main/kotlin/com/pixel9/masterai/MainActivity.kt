package com.pixel9.masterai

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.pixel9.masterai.platform.AndroidPlatformContext
import com.pixel9.masterai.ui.MasterAiApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        applySystemBars(darkTheme = false)
        AndroidPlatformContext.attachActivity(this)
        setContent {
            MasterAiApp(onThemeChanged = ::applySystemBars)
        }
    }

    private fun applySystemBars(darkTheme: Boolean) {
        val statusBarStyle = if (darkTheme) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        val navBarStyle = if (darkTheme) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = statusBarStyle, navigationBarStyle = navBarStyle)
    }

    override fun onResume() {
        super.onResume()
        AndroidPlatformContext.attachActivity(this)
    }

    override fun onDestroy() {
        AndroidPlatformContext.detachActivity(this)
        super.onDestroy()
    }
}
