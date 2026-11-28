package com.pixel9.masterai

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.pixel9.masterai.ui.MasterAiApp

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Master AI \u2014 AI Engineer Command Center",
        state = rememberWindowState(width = 430.dp, height = 880.dp)
    ) {
        MasterAiApp()
    }
}
