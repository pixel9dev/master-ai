package com.pixel9.masterai

import androidx.compose.ui.window.ComposeUIViewController
import com.pixel9.masterai.ui.MasterAiApp
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController {
    MasterAiApp()
}
