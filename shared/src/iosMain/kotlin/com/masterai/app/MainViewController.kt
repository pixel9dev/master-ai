package com.masterai.app

import androidx.compose.ui.window.ComposeUIViewController
import com.masterai.app.ui.MasterAiApp
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController {
    MasterAiApp()
}
